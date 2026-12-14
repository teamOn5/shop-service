# 쇼핑몰 Outbox 운영 관리

`shop_outbox`에 쌓인 쇼핑몰 이벤트를 Kafka로 보내는 과정의 설정, 실패 처리, 정리, 재처리 방법을 정리한다.
Read DB 동기화는 [read-db-sync.md](read-db-sync.md)를 참고한다.

## 상태 흐름

```
PENDING ──전송 성공──▶ SENT ──7일 후 정리──▶ (삭제, 쇼핑몰별 최신 행은 유지)
   │
   ├─ 다시 보내면 될 오류 ──▶ PENDING (재시도 대기, 1초부터 두 배씩 최대 5분)
   │                           └─ 10번 실패 ──▶ FAILED
   └─ 다시 보내도 실패하는 오류 ─────────────▶ FAILED (바로)

FAILED ──재처리(서버 시작 시 환경변수)──▶ PENDING (같은 이벤트 ID로 다시 전송)
```

- Relay는 PENDING만 보낸다. **FAILED는 자동으로 다시 보내지 않는다.**
- 같은 쇼핑몰 이벤트는 저장 순서대로 보낸다. 앞 이벤트가 재시도 대기 중이면 뒤 이벤트도 기다린다.

## Kafka 전송 실패 처리

| 오류 종류 | 예 | 처리 |
|---|---|---|
| 다시 보내면 될 오류 | 브로커 장애, 네트워크 오류, 타임아웃, 권한·토픽 설정 오류 | 기존 정책: 재시도 대기 후 다시 전송, 10번 실패하면 FAILED. 이번 실행은 멈춘다. |
| 다시 보내도 실패하는 오류 | 메시지 크기 초과(`RecordTooLargeException`), 직렬화 실패(`SerializationException`) | **바로 FAILED**. 이번 실행은 멈추지 않고 다음 이벤트를 계속 보낸다. |

- 권한·토픽 설정 오류는 모든 이벤트가 똑같이 실패하므로 "다시 보내면 될 오류"로 둔다. 바로 FAILED로 두면 설정 실수 한 번에 모든 이벤트가 FAILED가 된다.

### ⚠ 바로 FAILED가 된 이벤트는 재처리하지 않으면 계속 누락된다

- FAILED 이벤트는 Relay가 다시 보내지 않는다. **재처리를 실행하지 않으면 그 이벤트는 다른 서비스에 영영 전달되지 않는다.**
- 같은 쇼핑몰의 뒤 이벤트는 기다리지 않고 먼저 나간다. 나중에 재처리하면 **그 이벤트만 순서가 뒤바뀌어 늦게 도착한다.**
  - 예: A(실패) → B, C 전송 → A 재처리 시 받는 쪽 도착 순서는 B, C, A
- 로그 `Outbox 이벤트를 다시 보내도 실패하는 오류라 바로 FAILED로 바꿉니다.` 가 보이면 원인(메시지 크기 등)을 해결한 뒤 재처리한다.
- 원인을 해결하지 않고 재처리하면 같은 오류로 다시 바로 FAILED가 된다.

이전(PR4)과 비교:

| | 이전 | 지금 |
|---|---|---|
| 메시지 크기 초과 등 | 약 8.5분 동안 10번 재시도 후 FAILED | 바로 FAILED |
| 그동안 같은 쇼핑몰 뒤 이벤트 | 8.5분 동안 막힘 | 바로 전송 |
| 다른 쇼핑몰 이벤트 | 실패할 때마다 이번 실행이 멈춰 함께 늦어짐 | 영향 없음 |
| 최종 도착 순서 | 실패 이벤트 빠짐, 뒤 이벤트 전송 (같음) | 같음 |

## Kafka Producer 설정

`application.yaml`을 고치지 않아도 아래 기본값이 적용되고, 환경변수로 바꿀 수 있다.

| 설정 | 환경변수 | 기본값 | Kafka 기본값 | 의미 |
|---|---|---|---|---|
| `shop.kafka.producer.max-block-ms` | `SHOP_KAFKA_PRODUCER_MAXBLOCKMS` | 5000 | 60000 | 브로커 정보를 못 받을 때 `send()`가 멈춰 있는 최대 시간 |
| `shop.kafka.producer.request-timeout-ms` | `SHOP_KAFKA_PRODUCER_REQUESTTIMEOUTMS` | 5000 | 30000 | 브로커 요청 한 번의 응답 대기 |
| `shop.kafka.producer.delivery-timeout-ms` | `SHOP_KAFKA_PRODUCER_DELIVERYTIMEOUTMS` | 10000 | 120000 | `send()` 후 성공/실패가 확정되기까지 최대 시간 (Producer 내부 재시도 포함) |
| `shop.kafka.producer.send-wait-ms` | `SHOP_KAFKA_PRODUCER_SENDWAITMS` | 15000 | - | Relay가 전송 결과를 기다리는 시간 |
| `acks` | (고정) | `all` | `all` | 복제본까지 저장돼야 성공 |
| `enable.idempotence` | (고정) | `true` | `true` | 내부 재시도 중 중복·순서 뒤바뀜 방지 |

- 위 값은 `spring.kafka.producer.*` 설정보다 우선한다. 타임아웃은 이 표의 환경변수로만 바꾼다.
- 브로커 주소는 기존처럼 `SPRING_KAFKA_BOOTSTRAP_SERVERS`를 사용한다.

### 값 사이의 규칙 (서버 시작 시 검사, 어기면 시작 실패)

1. `delivery-timeout-ms` ≥ `linger.ms`(기본 5) + `request-timeout-ms` — Kafka 클라이언트 규칙
2. `send-wait-ms` ≥ `delivery-timeout-ms` + 1000

규칙 2가 필요한 이유:

- Relay가 결과를 기다리는 시간이 Producer보다 짧으면, Relay는 실패로 기록했는데 Producer는 계속 보내고 있다.
  그 사이 브로커가 살아나면 첫 전송이 도착하고, Relay의 재시도도 도착해서 **같은 이벤트가 두 번 전달된다.**
- 기다리는 시간이 더 길면 Producer가 성공 또는 실패를 확정한 뒤에 기록하므로 이런 중복이 생기지 않는다.
- 단, 브로커가 저장한 직후 응답만 끊긴 경우처럼 Kafka 특성상 중복을 완전히 없앨 수는 없다. **받는 쪽은 eventId로 중복을 걸러야 한다.**

시간 계산:

- 이벤트 1건 최대 대기: `max-block-ms`(브로커 정보 대기) + `send-wait-ms` 안에 결과 확정 → 기본값 기준 실패도 약 5~10초 안에 확정
- Relay는 첫 실패에서 멈추므로 한 번 실행에서 실패 대기는 1건뿐이다.
- 10번 실패해서 FAILED가 되기까지: 재시도 대기 합계 약 8.5분 + 시도마다 최대 10초

## SENT 이벤트 정리

| 설정 | 환경변수 | 기본값 |
|---|---|---|
| `shop.outbox.cleanup.enabled` | `SHOP_OUTBOX_CLEANUP_ENABLED` | `true` |
| `shop.outbox.cleanup.cron` | `SHOP_OUTBOX_CLEANUP_CRON` | `0 0 4 * * *` (매일 04:00, 서버 시간대) |
| `shop.outbox.cleanup.retention-days` | `SHOP_OUTBOX_CLEANUP_RETENTIONDAYS` | `7` |
| `shop.outbox.cleanup.batch-size` | `SHOP_OUTBOX_CLEANUP_BATCHSIZE` | `500` |

- 보낸 지 보관 기간이 지난 **SENT만** 지운다. PENDING·FAILED는 지우지 않는다.
- **쇼핑몰별 가장 최근 행은 남긴다.** Read DB 동기화 버전이 쇼핑몰별 최대 `outbox_id`라서, 지우면 버전이 작아져 이후 동기화가 막힌다.
- 배치마다 짧은 트랜잭션으로 지운다. 여러 서버에서 동시에 돌아도 안전하다.
- 결과 로그: `Outbox SENT 이벤트 정리 완료: N건 삭제`

## FAILED 이벤트 재처리

### 실행 방법

1. 원인을 먼저 확인하고 해결한다. (로그의 `eventId`, `shop_outbox.last_error`)
   ```sql
   SELECT outbox_id, event_id, aggregate_uuid, event_type, attempt_count, last_error
   FROM shop_outbox WHERE outbox_status = 'FAILED' ORDER BY outbox_id;
   ```
2. 서버 한 대에 환경변수를 설정하고 재시작한다.
   ```
   SHOP_OUTBOX_FAILEDRETRY_ENABLED=true
   # 선택: 특정 이벤트만 (쉼표로 구분, 비우면 FAILED 전체)
   SHOP_OUTBOX_FAILEDRETRY_EVENTIDS=eventId1,eventId2
   ```
3. 로그에서 결과를 확인한다.
   ```
   FAILED Outbox 이벤트 재처리 완료: RetryResult[reset=…, skipped=…, orderWarnings=…]
   ```
4. **완료 후 `SHOP_OUTBOX_FAILEDRETRY_ENABLED`를 `false`로 바꾸거나 지우고 다시 배포한다.** (기본값 `false`)

### 동작과 주의사항

- FAILED → PENDING, 재시도 횟수 0으로 초기화. 실제 전송은 Relay가 기존 규칙대로 한다.
- **이벤트 ID와 내용은 그대로** 다시 보낸다. 받는 쪽은 같은 이벤트로 인식할 수 있다.
- FAILED인 행만 바꾸므로 여러 번 또는 여러 서버에서 실행해도 한 번만 바뀐다.
- `orderWarnings`: 같은 쇼핑몰의 나중 이벤트가 이미 전송된 경우다. 이 이벤트는 **순서가 뒤바뀌어 도착한다.**
  - Read DB 동기화는 이벤트를 신호로만 쓰고 MySQL 최신 값을 다시 읽으므로 영향이 없다.
  - 다른 서비스가 payload 값을 그대로 쓴다면 `occurredAt`으로 오래된 이벤트를 걸러야 한다.
- 다시 10번 실패하면 또 FAILED가 된다. 장애가 계속되면 원인 해결 후 다시 실행한다.

## Kafka 담당자 협의 사항 (인프라 영역)

shop-service 코드에서는 다루지 않고 협의가 필요한 항목이다.

1. **브로커 주소**: dev 배포에 `SPRING_KAFKA_BOOTSTRAP_SERVERS`가 없다. (prod는 있음)
2. **토픽 `shop.events`**: 직접 생성 또는 자동 생성 여부, 파티션 수, 복제 수(replication factor), `min.insync.replicas`, 보관 기간.
   - `acks=all`은 `min.insync.replicas`와 함께 정해야 의미가 있다.
   - 메시지 key는 shopUuid라 파티션 수를 나중에 늘리면 같은 쇼핑몰 이벤트가 다른 파티션으로 갈 수 있다.
3. **메시지 크기**: 브로커·토픽의 `message.max.bytes`. 초과하면 이벤트가 바로 FAILED가 된다.
4. **멱등 Producer 권한**: ACL을 쓰면 `IDEMPOTENT_WRITE` 권한이 필요하다.
5. **타임아웃 값**: 기본값(5초/5초/10초/15초)이 운영 네트워크에 맞는지. 환경변수로 조정한다.
6. **장시간 장애 정책**: 지금은 약 8.5분 넘게 장애가 이어지면 맨 앞 이벤트가 FAILED가 되고 뒤 이벤트가 먼저 나간다.
   일시적 오류는 FAILED 없이 계속 재시도할지 정해야 한다.
7. **Consumer**: 그룹 `shop-service-read-db`, `auto.offset.reset=earliest`. 6번 재시도 후 건너뛴다. DLT가 필요한지.
8. **이벤트 형식**: key = shopUuid, value = common-event Envelope JSON. 받는 서비스는 eventId로 중복을 걸러야 한다.
