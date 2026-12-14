# shop-service 연동 점검 (2026-12-09)

프론트(`C:\livepick-FrontEnd`, 현재 `API_MODE=mock`)를 진짜 API로 바꾸기 전에 확인할 것을 정리한다.
기준: shop-service `feat/#64`, gateway-server `develop`(024fe90), live-service `develop`(1a45236).

## 1. 막히는 문제 (연동 전 반드시 해결)

### 1-1. 게이트웨이 라우트가 shop API 경로와 안 맞음
게이트웨이 shop 라우트는 `/api/v1/shops/**, /api/shop/**, /api/shops/**` 뿐이다.
shop-service 실제 경로는 아래라서 **게이트웨이를 거치면 전부 404**다.

| shop-service 경로 | 게이트웨이 매칭 |
|---|---|
| `/api/v1/shop/{shopUuid}/**` (사용자) | X |
| `/api/v1/shop/list/**` (Read DB) | X |
| `/api/v1/seller/shop/{shopUuid}/**` (셀러) | X |
| `/api/v1/seller/shops`, `/url-availability`, `/invitations/accept`, `/media/**` | X |

해결 방법 (둘 중 하나, 팀 결정 필요)
- A. 게이트웨이 shop 라우트에 `/api/v1/shop/**, /api/v1/seller/shop/**, /api/v1/seller/shops, /api/v1/seller/shops/url-availability, /api/v1/seller/shops/invitations/**, /api/v1/seller/shops/media/**` 추가.
  `/api/v1/seller/shops/**` 통째로 넣으면 live(`/seller/shops/*/lives/**`)·order(`/seller/shops/*/orders/**`) 경로를 가로챌 수 있다.
- B. shop 경로를 다른 서비스 규칙(복수형)에 맞춤: `/api/v1/shops/{shopUuid}/**`, `/api/v1/seller/shops/{shopUuid}/**`.
  live·order가 이미 `/api/v1/seller/shops/{shopUuid}/...`를 쓰므로 일관성은 B가 좋다. 프론트 `service/shop/*Api.ts`의 `base()`만 같이 바꾸면 된다.

### 1-2. 비로그인 조회가 막힘
게이트웨이는 `/api/v1/lives`, `/api/v1/products`, `/api/v1/shortforms` GET만 토큰 없이 통과시킨다.
프론트 `storefrontApi`는 매장 조회를 로그인 없이 부르므로 아래 GET을 공개 목록에 넣어야 한다.
- `GET /api/v1/shop/{shopUuid}`, `/business-info`, `/notices`, `/notices/{noticeUuid}`
- `GET /api/v1/shop/list`, `/api/v1/shop/list/{shopUuid}`

### 1-3. 헤더
게이트웨이는 토큰의 sub를 `X-Account-Id`, `X-User-Id`, `X-User-UUID`에 같이 넣는다. **shop-service는 2026-12-09부터 `X-Account-Id`만 읽는다** (없으면 400 COMMON4000).
프론트는 신원 헤더를 보내지 않는다. `shopSubscriptionApi.ts`가 `X-User-UUID`를 직접 넣는 코드는 삭제 대상 (게이트웨이가 지우고 다시 넣음).

## 2. MongoDB (live-service와 같은 서버, DB만 분리)

- live-service: GitHub Secret `SPRING_DATA_MONGODB_URI` → `spring.mongodb.uri`, dev 기본값 `mongodb://mongo:27017/live_db`.
- shop-service: dev compose 기본값 `mongodb://mongo:27017/shop_db` (DB 이름은 이미 다름).
- 위험: shop 저장소 Secret에 live와 **같은 URI(끝이 `/live_db` 등)**를 넣으면 같은 DB를 쓰게 된다.
- 해결(2026-12-09 반영): `spring.mongodb.database` 기본값 `shop_read_db` + compose `SPRING_MONGODB_DATABASE=shop_read_db`. Spring Boot 4.0.9 `MongoProperties.getMongoClientDatabase()`는 `database` 값을 URI의 DB 이름보다 우선한다(jar 확인).
  → Secret 값이 live와 같아도 shop은 `shop_read_db`에 저장된다. 컬렉션은 `shop_list_read`.
  → dev는 이전에 URI 기본값 `shop_db`를 쓰고 있었으므로, 배포 후 백필(`SHOP_READDB_BACKFILL_ENABLED=true` 1회)로 `shop_read_db`를 채운다. 기존 `shop_db`는 지우지 않는다.

설정 변경 (2026-12-09 shop 저장소에 반영 완료, 자세한 내용은 `integration-requests-2026-12-09.md`)
- `docker-compose.dev.yml` environment
  - `SPRING_MONGODB_DATABASE=shop_read_db`
  - `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092` (없으면 Outbox 발행·Read DB 동기화 Listener가 localhost:9092로 붙어 실패 → Mongo가 안 채워짐)
- `docker-compose.prod.yml` environment (현재 Mongo 항목이 아예 없음)
  - `SPRING_DATA_MONGODB_URI: ${SPRING_DATA_MONGODB_URI:-mongodb://localhost:27017}`
  - `SPRING_MONGODB_DATABASE: shop_read_db`
- GitHub shop-service 저장소 Secret `SPRING_DATA_MONGODB_URI` 등록 (live와 같은 값 가능)
- `application.yaml`은 `spring.mongodb.uri` = `SPRING_MONGODB_URI` → 없으면 `SPRING_DATA_MONGODB_URI` → 없으면 `mongodb://localhost:27017` 순서로 읽는다.
- 참고: prod compose 서비스 이름이 `test-service`로 되어 있다(복사 흔적). 서버에 이미 `app-shop-service` 컨테이너가 이 이름으로 떠 있어, 이름만 바꾸면 `container_name` 충돌로 배포가 실패할 수 있어 그대로 둠.

## 3. API 검토

| 구분 | 내용 | 제안 |
|---|---|---|
| 응답 형식 불일치 | `DELETE /seller/shop/{uuid}/members/{memberUserUuid}`는 `ResponseEntity<Void>`, 공지 삭제는 `ApiResponse<SellerResponse<Void>>` | 하나로 통일 |
| 중복 조회 | `/api/v1/shop/{uuid}`(MySQL)와 `/api/v1/shop/list/{uuid}`(Mongo)를 프론트가 둘 다 호출해 합침 | Read DB 단건 하나로 매장 헤더를 채우거나, 사용자 상세를 Mongo로 이동 |
| 내부 API | 2026-12-09 구현 완료 (아래 5절) | coupon-service 응답 파싱만 맞추면 됨 |
| 프론트에만 있는 데이터 | 매장 배송·반품·운영시간(`readMockExtras`), `rating` | DB 변경 금지 → 운영시간 등은 프론트에서 관리하기로 결정 |
| 이벤트 | live에 `LiveCancelReason.SHOP_INACTIVE` 존재 → shop.events 구독 가능성 | 운영상태 변경 이벤트 페이로드 live 담당자와 확인 |

## 4. 프론트 연결 표 (경로는 현재 백엔드와 일치)

| 프론트 파일 | 백엔드 |
|---|---|
| `shop/apply/shopApplyApi.ts` | `GET/POST /seller/shops`, `GET /seller/shops/url-availability`, `POST /seller/shops/invitations/accept` |
| `shop/dashboard/shopDashboardApi.ts` | `GET /seller/shop/{uuid}/dashboard` |
| `shop/settings/shopSettingsApi.ts` | `GET/PATCH /seller/shop/{uuid}`, `/operating-status`, `/business-info`, `/business-info/verification-requests`, `/customer-service` |
| `shop/member/shopMemberApi.ts` | `/members`, `/invitation-code`, `/invitation-code/reset`, `DELETE /members/{userUuid}` |
| `shop/notice/shopNoticeApi.ts` | `/seller/shop/{uuid}/notices/**` |
| `shop/media/shopMediaApi.ts` | `POST /seller/shops/media/upload-url`, `/{uploadId}/complete` |
| `shop/storefront/storefrontApi.ts` | `GET /shop/{uuid}`, `/business-info`, `/notices`, `/shop/list/{uuid}` |
| `shop/subscription/shopSubscriptionApi.ts` | `GET/PUT/DELETE /shop/{uuid}/subscription` |

진짜 API로 전환: 프론트 `.env.local`에서 `API_MODE=api`, `GATEWAY_ORIGIN=<게이트웨이 주소>` (1-1, 1-2 해결 후).

## 5. 내부 API (서비스 간 호출, 게이트웨이 미노출)

성공 응답은 `ApiResponse`로 감싸지 않고 본문만 반환한다. live·order FeignClient가 이 형식으로 읽는다.
실패는 기존과 같이 `ApiResponse` 에러 형식과 HTTP 상태로 응답한다.

| 메서드·경로 | 응답 | 실패 |
|---|---|---|
| `GET /api/v1/internal/shops/{shopUuid}` | `{shopUuid, shopName, shopStatus}` | 404 없음 |
| `GET /api/v1/internal/shops/{shopUuid}/operators` | `[{shopAdminId, shopId, shopUuid, userUuid, adminRole}]` (활동 중인 관리자) | 404 |
| `GET /api/v1/internal/shops/{shopUuid}/admins/{userUuid}/permissions` | `{"shopRole":"OWNER"}` | 404 쇼핑몰 없음, 403 관리자 아님 |
| `PATCH /api/v1/internal/shops/{shopUuid}/status` body `{"shopStatus":"ACTIVE"\|"SUSPENDED"}` | `{shopUuid, shopName, shopStatus}` | 400 다른 상태, 409 휴업 쇼핑몰 승인 |
| `PATCH /api/v1/internal/shops/{shopUuid}/business-info/verification` body `{"verificationStatus":"VERIFIED"\|"REJECTED","rejectionReason":"..."}` | 사업자 정보 | 400 반려 사유 없음, 404 사업자 정보 없음, 409 인증 요청 상태 아님 |

- DB 변경 없음. `user_id` 컬럼이 없어서 operators 응답에는 `userUuid`만 넣었다.
- 승인·정지는 상태가 실제로 바뀔 때만 `shop.events`에 상태 변경 이벤트를 발행한다. Read DB와 live가 이 이벤트로 반영한다.
- 같은 요청을 다시 보내면 그대로 성공한다(멱등). 동시 요청은 쇼핑몰 행 잠금으로 하나씩 처리한다.
- **coupon-service 확인 필요:** `ApiResponse<ShopPermissionResponse(role)>`로 읽고 있어서 위 계약(`{"shopRole":...}`, 감싸지 않음)과 다르다. live·order와 같게 `ShopPermissionResponse(ShopRole shopRole)` 직접 수신으로 바꿔야 한다.
- order-service SH-1의 로고 URL은 넣지 않았다. 지금 로고 주소는 만료되는 임시 URL이라 주문 스냅샷에 쓸 수 없다.
