# 쇼핑몰 Read DB(MongoDB) 동기화

쇼핑몰 목록·상세 조회용 MongoDB `shop_list_read` 컬렉션을 MySQL 원본과 맞추는 방법을 정리한다.

## 동작 방식

```
쇼핑몰 변경 (MySQL) ─ 같은 트랜잭션 ─▶ shop_outbox ─ Relay ─▶ Kafka shop.events
                                                              │ (key = shopUuid)
                                                              ▼
                                           ShopReadDbSyncListener (group: shop-service-read-db)
                                                              │ MySQL에서 최신 값을 다시 조회
                                                              ▼
                                               MongoDB shop_list_read 부분 갱신
```

- 이벤트(`ShopCreated`, `ShopUpdated`, `ShopStatusChanged`, `ShopSubscribed`, `ShopUnsubscribed`)는 **동기화 신호로만** 사용한다. payload 값은 쓰지 않고 MySQL에서 다시 읽는다.
- MongoDB는 `MongoTemplate` 부분 갱신(upsert)으로 처리한다. `MongoRepository.save` 전체 교체는 동기화에 쓰지 않는다.
- PENDING·SUSPENDED 쇼핑몰도 저장한다. 사용자 조회 API는 기존처럼 영업·휴업 쇼핑몰만 보여준다.

### 필드 소유

| 구분 | 필드 | 처리 |
|---|---|---|
| shop-service (MySQL 원본) | `shop_uuid`, `shop_name`, `shop_description`, `shop_status`, `logo_key`, `banner_key`, `subscriber_count`, `updated_at`, `sync_version` | 동기화할 때마다 `$set` |
| 다른 서비스 | `category_list`, `product_count` | 문서를 처음 만들 때만 `$setOnInsert` 초기값(`[]`, `0`) (`like_count`는 2026-12-10 제거: 쇼핑몰 좋아요 기능 없음), 이후 변경하지 않음 |

- `updated_at`: MySQL `Shop.updatedAt` (쇼핑몰 정보가 실제로 바뀐 시각). 구독자 수만 바뀌어서는 목록 정렬 순서가 바뀌지 않는다.
- `sync_version`: MySQL `shop_outbox`의 해당 쇼핑몰 최신 `outbox_id`.

### 중복·순서 역전 처리

- **중복 이벤트**: 항상 MySQL 최신 값으로 같은 결과를 만들기 때문에 여러 번 처리해도 안전하다.
- **오래된 데이터 덮어쓰기 방지**: Consumer Rebalance 등으로 늦게 도착한 처리가 더 오래된 값을 쓰려고 하면, 저장된 `sync_version`보다 작은 버전은 반영하지 않는다 (`STALE_SKIPPED`).
  - 같은 쇼핑몰의 변경은 쇼핑몰 행 잠금으로 순서대로 처리되므로 `outbox_id`는 쇼핑몰별로 계속 커진다.
  - 동기화는 버전을 먼저 읽고 쇼핑몰 정보를 나중에 읽어서, 함께 저장되는 값이 항상 그 버전 이후의 값이 되도록 한다.
- **실패 재시도**: 1초부터 두 배씩 늘려 최대 30초 간격으로 6번 재시도한다. 모두 실패하면 로그를 남기고 다음 메시지로 넘어간다. 넘어간 쇼핑몰은 다음 이벤트나 백필로 다시 맞춰진다.

> ⚠ `shop_outbox` 정리(삭제)는 **쇼핑몰별 가장 최근 행을 남긴다.** 최신 행까지 지우면 동기화 버전이 작아져 이후 동기화가 `STALE_SKIPPED`로 막힌다. 정리 방법은 [outbox-operations.md](outbox-operations.md)를 참고한다.

## 기존 쇼핑몰 백필

이벤트는 앞으로의 변경만 알려주므로, 이미 있는 쇼핑몰은 백필로 한 번 채운다.

### 실행 방법

1. 서버 한 대에 환경변수를 설정하고 재시작한다.
   ```
   SHOP_READDB_BACKFILL_ENABLED=true
   # 선택: 한 번에 읽을 쇼핑몰 수 (기본 100)
   SHOP_READDB_BACKFILL_PAGESIZE=100
   ```
2. 서버 시작 시 백필이 실행된다. 쇼핑몰 ID 순서로 페이지 단위로 읽고 쇼핑몰마다 동기화한다.
3. 로그에서 완료를 확인한다.
   ```
   Read DB 백필 완료: BackfillResult[pages=…, synced=…, skipped=…, failed=…]
   ```
   - `failed`가 0이 아니면 같은 로그의 `Read DB 백필 실패: shopUuid=…` 를 확인한다.
4. **완료 후 `SHOP_READDB_BACKFILL_ENABLED`를 `false`로 바꾸거나 지우고 다시 배포한다.** (기본값은 `false`)

### 주의사항

- 다시 실행해도 안전하다. shop-service 소유 필드만 갱신되고 `category_list`, `product_count`는 바뀌지 않는다.
- 서버 시작 과정에서 실행되므로 쇼핑몰이 많으면 시작이 늦어질 수 있다. 헬스 체크 대기 시간을 고려한다.
- 여러 서버에서 동시에 켜도 결과는 같지만 같은 작업을 여러 번 하게 되므로 서버 한 대에서만 켜는 것을 권장한다.
- 백필 중에 들어온 이벤트와 겹쳐도 `sync_version` 비교로 최신 값이 유지된다.

## 설정 값

| 설정 | 환경변수 | 기본값 | 설명 |
|---|---|---|---|
| `shop.read-db.backfill.enabled` | `SHOP_READDB_BACKFILL_ENABLED` | `false` | 서버 시작 시 백필 실행 |
| `shop.read-db.backfill.page-size` | `SHOP_READDB_BACKFILL_PAGESIZE` | `100` | 백필 한 페이지 크기 |
| `shop.read-db.sync.enabled` | `SHOP_READDB_SYNC_ENABLED` | `true` | `shop.events` 수신 동기화 켜기/끄기 |
| `shop.read-db.sync.group-id` | `SHOP_READDB_SYNC_GROUPID` | `shop-service-read-db` | Consumer Group ID |

> 환경변수 이름은 Spring 표준 규칙(속성 이름의 `.`을 `_`로, `-`는 빼고 대문자)을 따른 `SHOP_READDB_…` 형식을 권장한다. `SHOP_READ_DB_…` 형식도 Spring이 인식하지만 팀 설정에서는 한 가지로 통일한다.

## 운영 전 팀 확인 사항

- **MongoDB URI**: Spring Boot 4부터 `spring.data.mongodb.uri`는 더 이상 적용되지 않고 `spring.mongodb.uri`를 사용한다. 현재 `application.yaml`과 `SPRING_DATA_MONGODB_URI` 환경변수 구성이면 Atlas 대신 localhost로 접속할 수 있다.
- **Kafka**: dev 배포에 `SPRING_KAFKA_BOOTSTRAP_SERVERS`가 없다. `shop.events` 토픽 생성(파티션 수)과 Consumer Group ID 공유가 필요하다.
