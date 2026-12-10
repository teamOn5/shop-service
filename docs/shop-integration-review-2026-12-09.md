# Shop 서비스 전체 연동 점검 (2026-12-09)

코드·DB·Gateway·인프라는 바꾸지 않고 실제 소스만 대조했다.
표기: **[확인]** 소스에서 직접 확인 · **[테스트]** 실행해서 확인 · **[추정]** 소스로 판단했지만 실행 확인 안 함 · **[미확인]** 접근 불가

기준 커밋 (develop, common-module은 main)
| 저장소 | 커밋 | | 저장소 | 커밋 |
|---|---|---|---|---|
| shop (로컬, 미커밋 변경 18개 포함) | 2ed53fb | | gateway-server | 024fe90 |
| auth-service | 5c3250c | | user-service | 54cb037 |
| product-service | 8a18c91 | | category-service | 8f8512d |
| coupon-service | b7346b0 | | order-service | 4b3ee3d |
| live-service | 1a45236 | | shortform-service | 8e48010 |
| notification-service | 9ec952d | | common-module | 137b5af |
| front-end | 4ace173 | | | |

> 로컬 `C:\livepick-couponService`(쿠폰 권한 수정본)는 d0f49a5 기준이다. 원격 develop이 b7346b0(전체 쿠폰 목록 API 추가)으로 앞서 있어 PR 전에 develop을 받아야 한다.

---

## 1. 계정 식별과 UUID

### 1-1. 흐름 [확인]
1. auth: 가입 시 `UUID.randomUUID()` → `buyer_accounts.account_uuid` (구매자·셀러·관리자 한 테이블, `account_role`로 구분)
2. auth: JWT `sub` = accountUuid, `role` 클레임 = MEMBER/SELLER/MANAGER
3. gateway: `sub` → `accountId`. 클라이언트가 보낸 신원 헤더를 지운 뒤 `X-Account-Id`, `X-User-Id`, `X-User-UUID`에 **같은 값**, `X-User-Role`, `X-Internal-Token`(비밀키 설정 시)을 넣는다.
4. shop: `X-User-UUID`를 읽는다. **`X-Account-Id`는 아직 안 쓴다.**

→ shop DB의 사용자 컬럼 값은 출처가 JWT sub(accountUuid)라 **매핑 테이블 불필요**. 이름만 다르다.
예외: Gateway를 거치지 않고(Swagger·직접 포트) 임의 UUID로 만든 행은 계정과 연결되지 않는다 → 배포 DB에서 `buyer_accounts`와 대조 조회 필요 **[미확인]**.

### 1-2. UUID의 의미
| UUID | 의미 | 발급 |
|---|---|---|
| accountUuid (= accountId) | 로그인 계정 | auth |
| shopUuid | 쇼핑몰 | shop (`shop.shop_uuid`) |
| shopAdminId | `shop_admin` 행 PK(Long). **내부 API 경로의 `{shopAdminId}` 자리에는 실제로 accountUuid가 들어온다** | shop |
| productUuid / categoryUuid / couponUuid / liveUuid | 각 서비스 리소스 | 각 서비스 |

### 1-3. 이름 혼용 [확인]
| 위치 | 이름 | 실제 값 |
|---|---|---|
| shop DB `shop_admin.user_uuid`, `shop_subscription.subscriber_uuid`, `shop_invitation.invited_user_uuid`, `shop_media.uploader_user_uuid`, `shop_admin_history.target/actor_user_uuid` | user_uuid 계열 | accountUuid |
| shop API 헤더 | `X-User-UUID` | accountUuid |
| shop 내부 API operators 응답 | `userUuid` | accountUuid |
| common-event `ShopCreatedEvent.ownerUuid`, `ShopSubscribedEvent.userUuid` | owner/user | accountUuid |
| live·coupon 헤더 | `X-User-Id` | accountUuid |
| order·user 헤더 | `X-Account-Id` | accountUuid |
| product 헤더 | **`USER_UUID_HEADER`라는 이름 그대로**(상수 값 버그) → Gateway가 넣지 않음 | null |

**DB 컬럼은 그대로 둔다.** API·DTO·헤더 이름만 `accountId`로 맞춘다(엔티티는 `@Column(name="user_uuid")` 유지).

### 1-4. OWNER / STAFF
- shop: `ShopAdminRole { OWNER, STAFF }`, 셀러 응답 `sellerRole`, 내부 `shopRole` [확인]
- common-core `ShopRole { MEMBER, OWNER }` → **STAFF 없음** (main 137b5af 기준) [확인]
- 로컬 `C:\livepick-commonModule`에 STAFF 추가본 있음(미커밋, 미배포) [확인]

---

## 2. API Gateway

### 2-1. 현재 라우트 [확인]
`shop-service: /api/v1/shops/**, /api/shop/**, /api/shops/**` → **Shop 실제 경로와 하나도 맞지 않는다.**

| Shop 경로 | 인증 | Gateway 통과 |
|---|---|---|
| `GET /api/v1/shop/{shopUuid}`, `/business-info`, `/notices`, `/notices/{noticeUuid}` | 공개여야 함 | ✗ (라우트 없음, 공개 목록에도 없음) |
| `GET /api/v1/shop/list`, `/api/v1/shop/list/{shopUuid}` | 공개여야 함 | ✗ |
| `GET·PUT·DELETE /api/v1/shop/{shopUuid}/subscription` | 로그인 | ✗ |
| `/api/v1/seller/shops` (GET·POST), `/url-availability`, `/invitations/accept`, `/media/**` | SELLER | ✗ |
| `/api/v1/seller/shop/{shopUuid}/**` | SELLER | ✗ |
| `/api/v1/internal/**` | 서비스 간 | ✗ (노출 안 됨, 정상) |
| `/api/shop/v3/api-docs` | 공개 | ○ |

같은 문제: product `/api/v1/seller/shops/{shopUuid}/products`, coupon `/api/v1/seller/coupons/**`, `/api/v1/shop-coupons/**`도 라우트 없음.

### 2-2. 필요한 Gateway 변경 (Gateway 담당 작업, 이번엔 수정 안 함)
1. shop 라우트 경로 추가: `/api/v1/shop/**`, `/api/v1/seller/shop/**`, `/api/v1/seller/shops`, `/api/v1/seller/shops/url-availability`, `/api/v1/seller/shops/invitations/**`, `/api/v1/seller/shops/media/**`
   - `/api/v1/seller/shops/**` 통째로 넣으면 live(`/seller/shops/*/lives/**`), order(`/seller/shops/*/orders/**`), product(`/seller/shops/*/products`)를 가로챈다.
2. 공개 GET 허용: 현재 `isPublicCatalogGet`은 정확한 경로 3개만 비교 → 패턴 지원 필요: `GET /api/v1/shop/{uuid}`, `/api/v1/shop/{uuid}/business-info`, `/api/v1/shop/{uuid}/notices/**`, `/api/v1/shop/list/**`
3. `INTERNAL_TOKEN_SECRET` 설정 (dev compose에 없음 → 지금은 `X-Internal-Token` 미발급)
4. 전환 완료 뒤 `X-User-Id`, `X-User-UUID` 제거

### 2-3. 프론트 [확인]
- 백엔드 호출은 `GATEWAY_ORIGIN`(기본 운영 ALB) 경유. 개별 서비스 포트 직접 호출 없음.
- 예외: `AUTH_SERVICE_URL`(기본 `localhost:8080` = Gateway 포트)이 따로 있음 → `GATEWAY_ORIGIN`으로 통일 권장.
- 직접 신원 헤더: `shopSubscriptionApi.ts`(`X-User-UUID`), `shopCouponApi.ts`(`X-User-Id`) → 제거 대상 (Gateway가 어차피 지우고 다시 넣음).

### 2-4. Gateway 우회 [확인]
모든 서비스가 dev·prod에서 호스트 포트를 0.0.0.0으로 연다(shop 8282). Eureka 등록 주소가 `호스트IP:호스트포트`라 포트를 바로 닫으면 Gateway도 못 찾는다. 상세 조율 항목은 이전 보고와 같음(보안그룹·Docker 네트워크 등록·내부 토큰 ENFORCE).

---

## 3. Internal API

### 3-1. Shop이 제공하는 내부 API (로컬 미커밋 포함)
공통: 요청 헤더 없음 · 인증 없음(`X-Internal-Token` 검증 없음) · 성공은 본문만, 실패는 `ApiResponse` 에러 형식

| # | Method · URL | Path | Request | Response 200 | 실패 | 호출 서비스 | 상태 |
|---|---|---|---|---|---|---|---|
| 1 | `GET /api/v1/internal/shops/{shopUuid}` | shopUuid | — | `{shopUuid, shopName, shopStatus}` | 404 | order | **배포본은 ApiResponse로 감쌈 → order가 null로 읽어 모든 쇼핑몰 주문 불가 [추정]**. 로컬 수정본은 본문만 [테스트] |
| 2 | `GET .../{shopUuid}/operators` | shopUuid | — | `[{shopAdminId, shopId, shopUuid, userUuid, adminRole}]` | 404 | 없음 | 로컬만 [테스트] |
| 3 | `GET .../{shopUuid}/admins/{shopAdminId}/permissions` | shopUuid, shopAdminId(=accountUuid) | — | `{"shopRole":"OWNER"\|"STAFF"}` | 403 관리자 아님, 404 쇼핑몰 없음 | live, order, coupon | 로컬만 [테스트] |
| 4 | `PATCH .../{shopUuid}/status` | shopUuid | `{"shopStatus":"ACTIVE"\|"SUSPENDED"}` | 1번과 같음 | 400, 404, 409 | 없음(관리자 서비스 없음) | 로컬만 [테스트], **호출자 권한 확인 없음** |
| 5 | `PATCH .../{shopUuid}/business-info/verification` | shopUuid | `{"verificationStatus":"VERIFIED"\|"REJECTED","rejectionReason"}` | 사업자 정보 | 400, 404, 409 | 없음 | 로컬만 [테스트], **호출자 권한 확인 없음** |
| 6 | (없음) 사업자 정보·검증 상태 조회 | — | — | — | — | 요청 서비스 없음 | 필요 시 추가: `GET .../{shopUuid}/business-info` |

### 3-2. 호출 측과 계약 비교 [확인]
| 호출 서비스 | 호출 | 기대 형식 | 불일치 |
|---|---|---|---|
| order | #1 `getShop(String)` | 본문 `{shopUuid, shopName, shopStatus}` (String) | 배포본 래핑 문제(위). 로고 URL 요청(SH-1)은 만료 URL이라 미제공 |
| order | #3 | 본문 `{shopRole: String}`, 403/404=권한 없음 | 일치 |
| live | #3 (UUID, UUID) | 본문 `ShopPermissionResponse(ShopRole shopRole)` | **STAFF → common-core enum에 없음 → 변환 실패 → `EXTERNAL_SERVICE_ERROR`** |
| coupon | #3 + `X-User-Id` 헤더 | `ApiResponse<…(ShopRole role)>` → `.data().role()` | **NPE로 500**, 필드명 `role`≠`shopRole`, STAFF 없음 (로컬 수정본에서 해결, 미배포) |
| product | **외부 API** `GET /api/v1/seller/shop/{shopUuid}` + `X-User-UUID` | `ApiResponse{data: {sellerRole, data: {shopUuid, shopName, shopStatus}}}` | 현재 형식은 일치. 단 ① 내부 API가 아닌 외부 셀러 API를 Gateway 없이 직접 호출 ② **OWNER만 상품 등록 허용** ③ shop이 `X-Account-Id`로 바뀌면 깨짐 |
| auth, user, category, shortform, notification | 호출 없음 | — | — |

Shop → 다른 서비스 호출: **없음**. 쿠폰·상품·카테고리는 대시보드 등에서 아직 호출하지 않는다.

### 3-3. 응답 규칙 제안
내부 API: 성공 = 본문만, 실패 = `ApiResponse` 에러 + HTTP 상태. live·order·product(외부 API 제외)·명세와 맞고 coupon만 고치면 된다(로컬 수정 완료).

---

## 4. Swagger [확인]
- Shop 컨트롤러 9개에 `@Operation` 0개. springdoc 경로는 `/api/shop/v3/api-docs`(Gateway 카탈로그 등록됨).
- coupon은 `*ControllerDocs` 인터페이스 방식 사용 → 팀 관례로 보고 Shop도 같은 방식 제안.
- 작성 범위: 컨트롤러 9개 + 내부 1개 = 약 35개 API. API별 요약·설명, 필수 헤더(`X-Account-Id` — Gateway가 넣음), Path·Query 설명, 성공·실패 코드(ShopErrorCode 기준), 인증·권한(공개 / 로그인 / SELLER + 쇼핑몰 OWNER·STAFF / 오너 전용 / 내부), 예시.
- 내부 API는 별도 태그 `Internal - Shop`로 묶고 "Gateway 미노출" 표기.

---

## 5. Common Event

### 5-1. 버전 [확인]
| 모듈 | shop 사용 | 최신 태그 | 비고 |
|---|---|---|---|
| common-core | 0.2.1 | 0.2.1 | STAFF 추가 시 0.3.0 |
| common-web | 0.1.0 | 0.1.0 | 헤더 누락(`MissingRequestHeaderException`) 처리 없음 → 500 |
| common-event | 1.5.0 | **1.6.0** | 차이는 live 입장·퇴장 이벤트 추가뿐 → shop 영향 없음, 올려도 됨 |
| common-monitoring | 0.2.0 | 0.4.0 | 팀 결정으로 0.2.0 유지 중 |
| common-auth | 미사용 | 0.2.0 | `@CurrentUser`, yaml 경로 규칙, 내부 토큰 |

### 5-2. 발행·수신 [확인]
| 토픽 | 발행 | 수신 |
|---|---|---|
| `shop.events` | **shop** (Outbox → Relay, key=shopUuid): ShopCreated, ShopUpdated, ShopStatusChanged, ShopSubscribed, ShopUnsubscribed | **shop 자신**(Read DB, group `shop-service-read-db`). live·notification 등 다른 수신자 없음 |
| `product.events` | 정의만 있음. **product-service는 common-event 의존성도 없고 발행 안 함** | 없음 |
| `coupon.events`, `live.events`, `order.events` | 각 서비스 | shop 수신 안 함 |

- `ShopStaffInvited`: common에 정의돼 있지만 shop은 발행 안 함(초대가 코드 방식이라 대상 계정이 없음).
- `ShopUpdatedEvent.logoUrl/bannerUrl`에 shop은 **S3 objectKey**를 넣는다 → 이름과 값이 다름. 수신자가 생기기 전에 문서화 또는 필드 정리 필요.
- 중복·순서: 이벤트는 신호로만 쓰고 MySQL에서 다시 읽음 + `sync_version`(outbox_id) 비교로 오래된 값 차단. 재시도 6회 후 건너뜀(DLT 없음), 백필로 복구.
- live 코드 주석은 "쇼핑몰 정지는 shop 이벤트로 읽기 모델에 반영"이라 하지만 수신 코드는 없음 → 정지된 쇼핑몰도 라이브 가능 [확인].

### 5-3. Read DB가 이벤트로 갱신되는지
- 로직: 단위·로컬 Mongo 확인까지 됨(이전 작업) [테스트].
- dev 배포: **dev compose에 `SPRING_KAFKA_BOOTSTRAP_SERVERS` 없음 → Outbox 발행·수신 모두 localhost:9092로 붙어 실패 → Read DB 갱신 안 됨 [추정]**.
- prod: Kafka 주소는 있으나 **Mongo 환경변수 없음** → localhost:27017로 접속 시도 [추정].

---

## 6. MongoDB Read DB

### 6-1. 현재 [확인]
- DB: URI의 DB 이름(dev 기본 `shop_db`), 로컬 `shop_read_db`. Collection `shop_list_read`, 쇼핑몰 1개 = 문서 1개, `_id` = MySQL `shop_id`(Long).
| 필드 | 타입 | 출처 | 비고 |
|---|---|---|---|
| `_id` | Long | shop.shop_id | |
| `shop_uuid` | String | shop.shop_uuid | **인덱스 없음** |
| `shop_name`, `shop_description` | String | shop | |
| `shop_status` | String(enum) | shop.shop_status | 목록 필터 |
| `logo_key`, `banner_key` | String | shop_media.object_key | 조회 시 임시 URL 발급 |
| `subscriber_count` | Long | shop_subscription 집계 | |
| `updated_at` | Date | shop.updated_at | 목록 정렬 |
| `sync_version` | Long | 최신 shop_outbox.outbox_id | 오래된 갱신 차단 |
| `category_list`, `product_count` | List/Long | **다른 서비스 — 갱신 경로 없음** | 항상 `[]`, `0` (`like_count`는 2026-12-10 제거) |

### 6-2. 문제·제안
1. **인덱스 없음**: `spring.data.mongodb.auto-index-creation` 꺼짐, `@Indexed` 없음. 제안 (기존 데이터 영향 없음, 추가만):
   - `{shop_uuid: 1}` unique
   - `{shop_status: 1, updated_at: -1, _id: -1}` (목록 필터+정렬)
   - 생성 방법: 배포 DB에 `createIndex` 1회 실행(운영 담당) 또는 앱 시작 시 `IndexOperations.ensureIndex`. unique 생성 전에 `shop_uuid` 중복 확인 쿼리 먼저.
2. **연관 정보(상품 수·카테고리·좋아요)**: 공급 이벤트가 없다. 제안 순서
   - product-service가 `product.events` 발행(ProductCreated에 shopUuid·categoryUuid 있음). **ProductDeleted·SoldOut에는 shopUuid 없음** → product 담당에게 shopUuid 추가 요청(common-event 변경) 또는 shop이 productUuid→shopUuid 보조 컬렉션 유지.
   - shop이 `product.events` 수신 → `product_count` `$inc`, `category_list` `$addToSet`. 중복 방지를 위해 `processed_event`(eventId unique) 보조 컬렉션 필요(새 컬렉션 추가, 기존 데이터 변경 없음).
   - 좋아요: 담당 서비스 없음 → 2026-12-10 제거 (쇼핑몰 좋아요 기능 없음).
3. 기존 데이터: 삭제·구조 변경 없이 위 필드는 이미 있으므로 값만 채워진다. 재동기화는 기존 백필(`SHOP_READDB_BACKFILL_ENABLED`)로 shop 소유 필드만 다시 채운다. 상품 수 등은 product 쪽 백필 이벤트나 일괄 집계 API가 필요하다.

---

## 7. Docker Compose·환경변수 (팀 공용 파일, 이번엔 수정 안 함)

| 항목 | dev (`docker-compose.dev.yml`) | prod (`docker-compose.prod.yml`) |
|---|---|---|
| Mongo URI | `SPRING_DATA_MONGODB_URI`, `SPRING_MONGODB_URI` (기본 `mongodb://mongo:27017/shop_db`) | **없음** → `SPRING_MONGODB_URI: ${SPRING_DATA_MONGODB_URI}` 추가 |
| DB 고정 | 없음 → `SPRING_MONGODB_DATABASE=shop_db` | 없음 → 같음 |
| Kafka | **없음** → `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092` | 있음 |
| S3 인증 | 없음 (live는 `~/.aws` 마운트 + `AWS_PROFILE`) → 미디어 업로드 실패 가능 [추정] | 없음 → 같음 |
| 포트 | `8282:8282` | **`8282:8080`인데 앱은 8282에서 뜸** → 접속 불가 가능성 [추정]. `SERVER_PORT=8080` 또는 `8282:8282` |
| 서비스 키 | shop-service | **`test-service`**(복사 흔적) |
| healthcheck | 없음 | 없음 → `/actuator/health` 기반 추가 제안 |

- Mongo 컨테이너: shop 저장소에는 Mongo 컨테이너 정의가 없다. dev는 같은 `spharos` 네트워크의 `mongo` 컨테이너를 가정 — **존재 여부 [미확인]**. 배포는 Atlas URI를 Secret으로 받는 구조(문서 기준) [추정].
- 계정·비밀번호: yaml에 없음, 모두 환경변수/Secret [확인]. 로컬 개발용 compose(live의 `docker-compose-local.yml`처럼 `.env` 사용)는 shop에 없음 → 추가 제안.
- 충돌: live도 같은 Mongo를 쓰면 DB 이름으로만 분리됨 → `SPRING_MONGODB_DATABASE=shop_db` 고정이 안전장치 (Boot 4.0.9 `getMongoClientDatabase()`가 database 우선, jar 확인).
- `application.yaml`의 `spring.data.mongodb.uri`는 Boot 4에서 무시됨 → 환경변수 `SPRING_MONGODB_URI`로만 동작. yaml을 `spring.mongodb.uri: ${SPRING_DATA_MONGODB_URI}` + `database: ${SPRING_MONGODB_DATABASE:shop_db}`로 바꾸는 것도 제안(팀 승인 필요).
- actuator `health show-details: always` → 직접 포트로 DB·Redis 상태가 노출됨. `when-authorized` 제안.

## 8. Workflow·YAML [확인]
| 파일 | 현재 | 문제·제안 |
|---|---|---|
| `ci.yml` (PR → develop/main) | `GITHUB_TOKEN: secrets.SECRET_TOKEN`, `./gradlew clean build -x test` | **테스트를 CI에서 안 돌림** → `-x test` 제거 제안(H2 테스트 프로필, Mongo·Kafka는 지연 연결) |
| `deploy-dev.yml` (develop push, self-hosted Windows) | `GH_PACKAGES_TOKEN \|\| GITHUB_TOKEN`, bootJar, compose up, Mongo Secret만 전달 | Kafka·S3·Mongo DB 이름 미전달. 토큰 Secret 이름이 ci와 다름(`SECRET_TOKEN` vs `GH_PACKAGES_TOKEN`) |
| `deploy-prod.yml` | Docker Hub 이미지, SSH로 `~/infra-backend/.env`를 **덮어쓰기(`cat >`)** | 같은 EC2의 다른 서비스가 이 파일을 쓰면 서로 지움 [추정]. compose에 Mongo·S3 변수 없음 |

- GitHub Packages 인증: 공개 패키지도 토큰 필요. 로컬은 `githubUsername/githubToken` 속성(커밋 제외 `gradle.properties`) 또는 환경변수.

---

## 10. 최종 보고

### 10-1. 정상 구현 (확인 수준 표기)
- 셀러·사용자 API(쇼핑몰·사업자·고객센터·공지·직원·초대·구독·미디어 업로드) — 컨트롤러 존재 [확인], 일부 단위 테스트 [테스트]
- Outbox → Kafka 발행, 재시도·정리 스케줄러 [확인], Read DB 동기화 로직·백필 [테스트(로컬)]
- 내부 API 5개(로컬 미커밋) [테스트], 동시성(승인·인증 결과) [테스트]
- sellerRole(OWNER/STAFF) 응답, 오너 전용 기능 서버 차단 [확인]

### 10-2. 아직 연동 안 됨
- Gateway 경유 접근 전부(라우트 없음), 비로그인 매장 조회
- 다른 서비스 → shop 권한 조회(엔드포인트 미배포), STAFF 역할
- Read DB의 상품 수·카테고리(좋아요는 2026-12-10 제거), 다른 서비스의 shop 이벤트 수신(live 정지 반영 등)
- dev Kafka·S3, prod Mongo·S3·포트
- Swagger 문서, 내부 API 인증(내부 토큰)

### 10-3. 계약 불일치 — 3-2 표 참고 (order 래핑, live STAFF, coupon 래핑·필드명, product 외부 API·OWNER 전용)

### 10-4. UUID·식별 — 1-3 표 참고 (값은 하나, 이름·헤더가 5가지, product 헤더 상수 버그)

### 10-5. Common Event — 5절 (발행자 shop뿐, 수신자 shop뿐, product 미발행, 1.6.0 업 가능, logoUrl에 key)

### 10-6. Mongo 제안 — 6-2 (인덱스 2개, product.events 수신 + processed_event, 기존 데이터 변경 없음)

### 10-7·10-8. Compose·Workflow — 7·8절

### 10-9. 수정이 필요한 파일
**shop (내 담당)**
- 컨트롤러 9개: `X-Account-Id` 전환 (`ShopWebExceptionHandler` 메시지 포함)
- `dto/response/ShopOperatorResponse`(`userUuid`→`accountId`), `InternalShopController`(경로 변수 이름, 관리자 API 권한 확인)
- Swagger: `controller/docs/*ControllerDocs` 10개 신규
- `document/ShopListRead` 또는 인덱스 초기화 설정 1개
- (2단계) `event/ProductEventListener` 등 product.events 수신, `processed_event` 문서
- `build.gradle`: common-event 1.6.0, common-core 0.3.0, (선택) common-auth — **팀 승인 필요**
- `application.yaml` Mongo 키 — **팀 승인 필요**
- `docker-compose.dev.yml`, `docker-compose.prod.yml`, `.github/workflows/*.yml` — **팀·인프라 승인 필요**

**다른 저장소 (담당자 요청)**
- common-module: `ShopRole.STAFF`(로컬 완료), common-web 헤더 누락 400 처리
- coupon: 로컬 수정본(권한·헤더) + 헤더 누락 400
- live: common-core 0.3.0, `X-Account-Id`
- order: 변경 없음(배포 순서만 맞추면 됨)
- product: 헤더 상수 버그, shop 내부 API로 전환, STAFF 허용 여부 결정, product.events 발행
- gateway: 2-2 목록
- front-end: 직접 신원 헤더 제거, `AUTH_SERVICE_URL` 통일, 쿠폰·상품 셀러 경로 맞추기

### 10-10. 작업 순서와 PR 분리 (의존성 높은 것부터)
| 순서 | PR | 저장소 | 선행 조건 | 위험 |
|---|---|---|---|---|
| 1 | 내부 API 5개 + 테스트 (로컬 완료분) | shop | 없음 | 배포 시 order 즉시 정상화, coupon(구버전)은 500 → **2보다 늦게 배포하거나 같이** |
| 2 | ShopRole STAFF | common-module | 없음 | 값 추가만, 기존 서비스 영향 없음 |
| 3 | 쿠폰 권한·헤더 + 헤더 누락 400 | coupon | 2 배포(0.3.0) | develop 최신 반영 필요 |
| 4 | Gateway 라우트·공개 GET·내부 토큰 비밀키 | gateway | 없음 | 경로 겹침 순서 |
| 5 | compose·workflow (Kafka, Mongo DB 고정, prod Mongo·S3·포트·서비스 키) | shop (인프라 승인) | 없음 | prod 포트 수정은 재배포 필요 |
| 6 | `X-Account-Id` 전환 + operators `accountId` + 관리자 API 권한 | shop | 4 (Gateway가 X-Account-Id 전달 — 이미 됨) | product가 `X-User-UUID`로 직접 호출 중 → 7과 같이 |
| 7 | product: 헤더 버그·내부 API 전환·STAFF 정책 | product | 1, 6 | |
| 8 | live: common-core 0.3.0, `X-Account-Id` | live | 2 | |
| 9 | Swagger 문서 | shop | 6 (헤더 확정 후) | 없음 |
| 10 | Mongo 인덱스 | shop (+운영 1회 실행) | 5 | unique 전 중복 확인 |
| 11 | product.events 발행 → shop 수신(상품 수·카테고리) | product, common-event, shop | 7 | 이벤트에 shopUuid 추가 합의 |
| 12 | common-auth 도입·내부 토큰 LOG→ENFORCE, 예전 헤더 제거 | 전체 | 1~8 | 순서 틀리면 401·400 |
| 13 | 프론트 헤더·경로 정리 | front-end | 4 | |
