# Shop 통합 작업 결과와 담당자 요청서 (2026-12-09)

표기: **[테스트]** 실제 실행해서 확인 · **[확인]** 소스로 확인 · **[미확인]** 실제 환경에서 확인 못 함

---

## 1. Shop 저장소 변경 파일과 이유

### 계정 식별 (X-Account-Id 전환)
| 파일 | 변경 | 이유 |
|---|---|---|
| `controller/SellerShopController`, `SellerShopsController`, `SellerShopMemberController`, `SellerShopNoticeController`, `SellerShopMediaController`, `UserShopSubscriptionController` | 헤더 `X-User-UUID` → `X-Account-Id` (우회 헤더 지원 없음) | Gateway가 JWT sub를 `X-Account-Id`로 전달, 팀 표준 통일 |
| `exception/ShopWebExceptionHandler` | 누락 메시지를 X-Account-Id로 | 헤더 없으면 400 COMMON4000 |
| `controller/InternalShopController` | 권한 조회 경로 변수 `{shopAdminId}` → `{accountId}` (URL 형태 동일) | 실제 값이 계정 ID라 이름 정정. 호출 측 영향 없음 |
| `dto/response/ShopOperatorResponse` | `userUuid` → `accountId` | 같은 값, 이름 통일 (아직 호출하는 서비스 없음) |

DB 컬럼(`shop_admin.user_uuid` 등)은 그대로. 컬럼 값이 원래 JWT sub(auth 계정 UUID)라 데이터 변환 불필요.

### 내부 API (이전 작업분, 이번 PR에 포함)
`InternalShopController`, `dto/request/InternalShopStatusRequest`, `InternalVerificationResultRequest`, `dto/response/ShopPermissionResponse`, `ShopOperatorResponse`, `ShopErrorCode`(5개 추가), `model/ShopModel`·`ShopBusinessInfoModel`, `service/ShopAdminService(Impl)`·`ShopService(Impl)`·`ShopBusinessInfoService(Impl)` — 운영자 목록, 권한 조회, 승인·정지, 사업자 인증 결과 반영. 성공 응답은 본문만(order·live·coupon Feign 계약).

### Read DB (MongoDB)
| 파일 | 변경 | 이유 |
|---|---|---|
| `src/main/resources/application.yaml` | `spring.data.mongodb.uri` → `spring.mongodb.uri` + `spring.mongodb.database: ${SPRING_MONGODB_DATABASE:shop_read_db}` | Boot 4는 `spring.data.mongodb.*`를 무시함. DB 이름을 고정해 같은 Mongo를 쓰는 다른 서비스와 분리 |
| `service/ShopReadDbIndexInitializer` (신규) | 시작 시 인덱스 2개 생성, 실패해도 서버는 계속 뜸 | `shop_list_read`에 인덱스가 하나도 없었음 |
| `src/test/resources/application-test.yaml` | 테스트용 DB `shop_read_db_test`, 인덱스 생성 끔 | 테스트가 로컬 `shop_read_db`를 건드리지 않게, CI에서 Mongo 대기 방지 |

### 실행 환경
| 파일 | 변경 | 이유 |
|---|---|---|
| `build.gradle` | common-event 1.5.0 → 1.6.0 | 최신 태그. 변경은 live 입장·퇴장 이벤트 추가뿐 (shop 영향 없음) |
| `docker-compose.dev.yml` | `SPRING_MONGODB_DATABASE=shop_read_db`, `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092`, healthcheck | Kafka 주소가 없어 Outbox 발행·Read DB 동기화가 localhost로 붙어 실패하던 문제 |
| `docker-compose.prod.yml` | 포트 `8282:8080` → `8282:8282`, Mongo URI·DB 이름, healthcheck | 앱이 컨테이너 안에서 8282로 떠서 기존 매핑으로는 접속 불가. Mongo 설정이 아예 없었음 |
| `docker-compose-local.yml`, `.env.example` (신규), `.gitignore`(`.env`) | 로컬용 Mongo 8.0 + Kafka 3.9.1 (볼륨·헬스체크) | 팀 관례(live·coupon의 `-local` compose)와 같은 방식, 비밀값은 `.env`에서만 |
| `.github/workflows/ci.yml` | `-x test` 제거 | PR에서 테스트가 실행되지 않았음 |

### Swagger
`controller/docs/*ControllerDocs` 9개 + `ShopApiDocs`(공통 문구), `config/OpenApiConfig`(첫 화면 설명), 컨트롤러 9개에 `implements ...Docs`. 36개 API에 용도·헤더·파라미터·예시·상태 코드·OWNER/STAFF 권한 설명.

### 테스트 (신규·수정)
`controller/SellerAccountPermissionTest`(13), `service/ShopReadDbIndexInitializerMongoIT`(2), `event/ShopReadDbKafkaSyncIT`(1), `ApiDocsTest`(+1), `InternalShopControllerTest`(필드명).

### 문서
`docs/frontend-integration.md`(헤더·DB 이름 갱신), 이 문서, `docs/shop-integration-review-2026-12-09.md`(점검 보고서).

---

## 2. Gateway 담당자 요청 (gateway-server 저장소)

현재 shop 라우트 `Path=/api/v1/shops/**,/api/shop/**,/api/shops/**` 는 Shop 실제 경로와 맞지 않아 **Gateway로는 Shop API를 하나도 쓸 수 없음** [확인].

### 2-1. shop-service 라우트 (교체)
```yaml
- id: shop-service
  uri: lb://shop-service
  predicates:
    - Path=/api/v1/shop/**,/api/v1/seller/shop/**,/api/v1/seller/shops,/api/v1/seller/shops/url-availability,/api/v1/seller/shops/invitations/**,/api/v1/seller/shops/media/**,/api/shop/**
```
- `/api/v1/seller/shops/**` 통째로 넣지 말 것: live(`/seller/shops/*/lives/**`)·order(`/seller/shops/*/orders/**`)·product(`/seller/shops/*/products/**`)를 가로챔.
- `/api/shop/**`는 Swagger 문서(`/api/shop/v3/api-docs`)용으로 유지.

### 2-2. 다른 서비스 라우트 (같이 맞춰야 셀러 화면이 동작)
- product-service: `/api/v1/seller/shops/*/products/**` 추가
- coupon-service: `/api/v1/seller/coupons/**`, `/api/v1/shop-coupons/**` 추가 (coupon 실제 경로)

### 2-3. 공개 GET (토큰 없이 허용)
`isPublicCatalogGet`이 정확한 경로 3개만 비교함. 다음 패턴을 GET에 한해 허용:
- `/api/v1/shop/{shopUuid}`, `/api/v1/shop/{shopUuid}/business-info`, `/api/v1/shop/{shopUuid}/notices`, `/api/v1/shop/{shopUuid}/notices/{noticeUuid}`
- `/api/v1/shop/list`, `/api/v1/shop/list/{shopUuid}`
- 주의: `/api/v1/shop/{shopUuid}/subscription`(GET 포함)은 **로그인 필요** → 공개에서 제외

### 2-4. 인증·권한
- `/api/v1/seller/**`는 SELLER·MANAGER만 통과 [확인]. 그런데 `GET/POST /api/v1/seller/shops`(내 쇼핑몰·개설 신청)와 `POST /api/v1/seller/shops/invitations/accept`(직원 참여)는 **아직 셀러가 아닌 일반 회원(MEMBER)도 호출해야 하는지** 정책 확인 필요. 그렇다면 이 3개는 로그인만 확인.
- `/api/v1/internal/**`는 라우트에 넣지 말고, 혹시 들어와도 404/403이 되도록 명시적 차단 권장.
- `INTERNAL_TOKEN_SECRET` 설정 (dev compose에 없음 → `X-Internal-Token` 미발급).
- 전체 전환 후 `X-User-Id`, `X-User-UUID` 발급 중단 (shop은 이미 안 씀. live·coupon 전환 후).

---

## 3. product-service 담당자 요청 (호환성 문제 있음)

현재 상품 등록 시 Shop을 이렇게 호출 [확인]:
`GET {shop-base-url}/api/v1/seller/shop/{shopUuid}` + 헤더 `X-User-UUID: {sellerId}` → `data.sellerRole == "OWNER"` && `data.data.shopStatus == "ACTIVE"`

1. **Shop이 `X-Account-Id`로 바뀌어 이 호출은 400 → product는 `REFERENCE_SERVICE_UNAVAILABLE`(등록 실패)이 됨.** 배포 순서를 맞추거나 아래 2로 바꿔야 함.
2. 셀러용 외부 API 대신 **내부 API 사용 권장**:
   - `GET /api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions` → `{"shopRole":"OWNER"|"STAFF"}` (403: 관리자 아님, 404: 쇼핑몰 없음)
   - `GET /api/v1/internal/shops/{shopUuid}` → `{"shopUuid","shopName","shopStatus"}`
   - 둘 다 ApiResponse로 감싸지 않은 본문.
3. `SellerProductController.USER_UUID_HEADER = "USER_UUID_HEADER"` → 헤더 이름이 문자열 그대로라 Gateway 값이 안 들어옴(버그). `X-Account-Id`로 수정.
4. **STAFF 허용 여부 결정**: 지금은 OWNER만 상품 등록 가능. 쿠폰은 OWNER·STAFF 모두 허용으로 정함 → 맞출지 결정.
5. (선택) `product.events` 발행: 지금 product는 common-event 의존성이 없고 이벤트를 발행하지 않음 → Shop Read DB의 상품 수·카테고리가 항상 0·빈 목록. 발행한다면 `ProductDeleted`·`ProductSoldOut`에도 `shopUuid`를 넣어 달라 (현재 없음).

## 4. live-service 담당자 요청
1. common-core **0.3.0**(ShopRole에 STAFF 추가) 배포 후 버전 올리기. 지금은 Shop이 `{"shopRole":"STAFF"}`를 주면 enum 변환 실패 → `EXTERNAL_SERVICE_ERROR` [확인].
2. 셀러 API 헤더 `X-User-Id` → `X-Account-Id` 전환.
3. 권한 조회 URL·응답은 변경 없음 (그대로 동작).
4. (참고) 정지된 쇼핑몰의 라이브 차단을 `shop.events`로 하겠다는 주석이 있으나 수신 코드가 없음. 필요하면 `ShopStatusChanged`(previousStatus, currentStatus) 수신.

## 5. 프론트엔드 담당자 요청
1. 모든 API는 `GATEWAY_ORIGIN`으로 호출 (개별 서비스 포트 직접 호출 코드는 없음 [확인]). `AUTH_SERVICE_URL`도 Gateway 주소로 통일 권장.
2. 신원 헤더 직접 전송 삭제: `service/shop/subscription/shopSubscriptionApi.ts`(`X-User-UUID`), `service/coupon/shop/shopCouponApi.ts`(`X-User-Id`). Authorization만 보내면 Gateway가 넣어 줌.
3. 셀러 응답은 `data.sellerRole`(OWNER/STAFF)로 화면 구분. OWNER 전용 메뉴: 구성원 목록, 초대코드, 직원 삭제.
4. 쇼핑몰 목록·상세(`/api/v1/shop/list/**`)의 `productCount`·`categoryList`는 공급 서비스가 없어 0·빈 목록 (`likeCount`는 2026-12-10 응답에서 제거: 쇼핑몰 좋아요 기능 없음) → 화면에서 숨기거나 "준비 중" 처리.
5. 쿠폰·상품 셀러 경로는 각 서비스 실제 경로 기준으로 맞추기 (Gateway 라우트 반영 후).

## 6. coupon-service / common-module (로컬 작업본, 별도 저장소)
- common-module: `ShopRole { MEMBER(@Deprecated), OWNER, STAFF }` — 로컬 `C:\livepick-commonModule` 미커밋. main 머지 시 common-core 0.3.0 자동 배포.
- coupon: 로컬 `C:\livepick-couponService` 미커밋 (d0f49a5 기준, 원격 develop은 b7346b0로 앞서 있음 → 최신 받은 뒤 PR). 남은 일: 헤더 누락 시 500 → 400 처리 추가(테스트 10개 실패 원인).

---

## 7. MongoDB Read DB

- **MySQL 스키마·데이터 변경 없음.** Mongo도 컬렉션·문서 구조 변경 없음, **인덱스 2개만 추가**:
| 이름 | 키 | 옵션 | 용도 |
|---|---|---|---|
| `uk_shop_list_read_shop_uuid` | `{shop_uuid: 1}` | unique | shopUuid 단건 조회, 중복 문서 방지 |
| `idx_shop_list_read_status_updated_at` | `{shop_status: 1, updated_at: -1, _id: -1}` | | 목록(상태 필터 + 최신순) |
- 생성 시점: 서버 시작 시 자동. 이미 있으면 그대로, 실패(중복·연결 불가)하면 경고 로그만 남기고 서버는 정상 시작. `SHOP_READDB_INDEX_ENABLED=false`로 끌 수 있음.
- 로컬 `shop_read_db.shop_list_read` 확인 결과 [테스트, 읽기 전용]: 문서 5개, `shop_uuid` 중복 0, `sync_version`·`logo_key` 없는 **예전 구조 문서 5/5** (`logo_url`, `banner_url`, `_class` 필드). → 백필 1회로 shop 소유 필드가 채워짐 (예전 필드는 남지만 읽지 않음, 삭제하지 않음).
- **dev DB 이름 변경 주의**: dev는 지금까지 URI 기본값 `shop_db`를 썼음. 이제 `shop_read_db`를 씀 → 배포 후 `SHOP_READDB_BACKFILL_ENABLED=true`로 한 번 재시작해 채우고 다시 끔. 기존 `shop_db` Mongo DB는 지우지 않음 (Read DB는 MySQL에서 언제든 다시 만들 수 있음).
- 연관 정보(상품 수·카테고리, 좋아요는 2026-12-10 제거): 공급 이벤트가 없어 이번에 수신 코드를 만들지 않음 (3-5 참고).

## 8. Common Event·Kafka
| 토픽 | 발행 | 수신 |
|---|---|---|
| `shop.events` (key=shopUuid) | shop (Outbox → Relay): ShopCreated, ShopUpdated, ShopStatusChanged, ShopSubscribed, ShopUnsubscribed | shop Read DB 동기화 (group `shop-service-read-db`). 다른 서비스 수신 없음 |
| `product.events` | 발행 서비스 없음 (product 미구현) | 없음 |
| `coupon.events`, `live.events`, `order.events` | 각 서비스 | shop은 수신 안 함 |

- 처리 방식: 이벤트는 신호로만 쓰고 MySQL 최신 값을 다시 읽어 `$set` 부분 갱신, `sync_version`(Outbox ID)보다 오래된 갱신은 무시, 재시도 6회 후 건너뜀(백필로 복구).
- `ShopUpdatedEvent.logoUrl/bannerUrl`에는 URL이 아니라 **S3 objectKey**가 들어감 (기존 동작, 수신자가 생기기 전에 정리 필요).

## 9. 테스트 결과

| 테스트 | 결과 | 환경 |
|---|---|---|
| 전체 `./gradlew clean build` (Mongo 접속 불가 상태로 CI 흉내) | **58개 중 55 통과, 3 건너뜀, 실패 0** | 로컬, H2 |
| `SellerAccountPermissionTest` OWNER·STAFF 구분, 다른 쇼핑몰·삭제·정지 직원 403, OWNER 전용 403, X-Account-Id 없음·예전 헤더만 → 400, 내부 권한 조회 STAFF 그대로 | 13/13 통과 | H2 + 실제 서비스 계층 |
| `ShopReadDbIndexInitializerMongoIT` 인덱스 생성·재실행·중복 시 문서 보존 | 2/2 통과 | 로컬 Mongo(인증 없음) + compose Mongo(계정 인증) 임시 DB |
| `ShopReadDbKafkaSyncIT` 상태 변경 → Outbox → Kafka → 리스너 → Mongo 반영, 오래된 버전 무시, 중복 반영 안전 | 1/1 통과 | 내장 Kafka + 로컬 Mongo·compose Mongo 임시 DB |
| `ApiDocsTest` Swagger 경로·설명·필수 헤더·태그 | 2/2 통과 | |
| 기존 테스트 (내부 API, 상태 변경 모델, 동시성, 사업자, 에러 코드 등) | 모두 통과 | |
| `docker-compose-local.yml` 실행 | Mongo·Kafka **healthy** 확인 후 정리 | Docker Desktop |
| dev·prod·local compose `docker compose config` | 문법 통과 | |
| 앱 이미지 안 `wget --spider` 지원 (헬스체크 명령) | 확인 | `eclipse-temurin:17-jre-alpine` |
| 로컬 `shop_read_db` 보존 | 테스트 전후 문서 5개·인덱스 동일 | 읽기 전용 확인 |

Mongo·Kafka 통합 테스트는 `SHOP_IT_MONGO_URI` 환경변수가 있을 때만 실행 (CI에서는 건너뜀):
`SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*IT"`

## 10. 실제 환경에서 확인하지 못한 항목 [미확인]
- Gateway 경유 호출, JWT → X-Account-Id 전달 (Gateway 라우트가 아직 없음)
- dev·prod 서버의 Mongo·Kafka 접속, `mongo` 컨테이너 존재 여부, prod Secret `SPRING_DATA_MONGODB_URI` 등록 여부
- 실제 Kafka 브로커(dev `kafka:29092`)로의 발행·수신 (내장 Kafka로만 확인)
- 앱 컨테이너 자체 실행과 헬스체크 (MySQL·Redis 접속 정보가 필요해 실행 안 함)
- GitHub Actions 실제 실행 (CI 시크릿 `SECRET_TOKEN` 존재 여부 포함)
- product·live·order·coupon이 실제로 Shop을 호출하는 경로
- S3 업로드 (dev·prod에 AWS 인증 설정 없음 — live처럼 `~/.aws` 마운트 또는 IAM Role 필요)

## 11. 배포 순서와 주의사항
1. **common-module** (ShopRole STAFF) main 머지 → common-core 0.3.0 배포
2. **coupon** (권한·X-Account-Id·헤더 누락 400) — 0.3.0 필요
3. **Gateway** 라우트·공개 GET·정책 (2절)
4. **product** 헤더 버그 수정 + 내부 API 전환 — **shop보다 먼저 또는 동시에** (아니면 상품 등록 실패)
5. **shop** (이 PR) — 배포 직후 dev에서 백필 1회 (`SHOP_READDB_BACKFILL_ENABLED=true` → 완료 로그 확인 → 끄기)
6. **live** common-core 0.3.0 + X-Account-Id
7. **프론트** 헤더 삭제·경로 정리

주의
- shop만 먼저 배포되면: order는 정상(내부 API는 이미 본문만), live·coupon은 STAFF/형식 문제로 실패, product 상품 등록 실패.
- prod 포트 매핑이 바뀌어 컨테이너가 새로 만들어짐 (데이터 영향 없음).
- prod compose 서비스 이름 `test-service`는 그대로 둠: 바꾸면 기존 `app-shop-service` 컨테이너와 이름이 겹쳐 배포가 실패할 수 있음. 바꾸려면 서버에서 기존 컨테이너를 먼저 내려야 함.
- prod `SPRING_DATA_MONGODB_URI` Secret이 비어 있으면 앱은 뜨지만 Read DB 기능(목록·동기화)은 실패함.
- `application.yaml`의 `spring.jpa.hibernate.ddl-auto: update`(기존 설정)는 엔티티가 바뀌면 MySQL 스키마를 자동 변경함. 이번 PR은 엔티티를 바꾸지 않았지만, 스키마 동결 방침이면 `validate`로 바꾸는 것을 팀에서 검토 권장.
- `deploy-prod.yml`이 `~/infra-backend/.env`를 통째로 덮어씀(기존 동작). 같은 서버의 다른 서비스가 이 파일을 쓰면 서로 값을 지울 수 있음 → 인프라 담당 확인.
