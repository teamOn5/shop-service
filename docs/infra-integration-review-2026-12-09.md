# Shop Service 인프라 연동 검토 결과 (2026-12-09 저녁)

기준 자료: 미디어 업로드(S3) 방식 문서, 프로젝트 인프라 접속 안내, MongoDB 관련 메모, 팀 저장소 최신본(live a6b8463, gateway 024fe90, front-end 4ace173), Shop 작업 트리(팀이 수정한 compose·workflow·`application.yaml` 포함).
비밀번호·토큰·SSH 키는 이 문서에 적지 않는다.

> 이 문서가 `integration-requests-2026-12-09.md`보다 나중에 작성됐다. 그 문서의 Mongo DB 이름(`shop_read_db`)과 포트(8282) 관련 내용은 팀이 compose·yaml을 바꾸면서 아래 내용으로 바뀌었다.

---

## 1. 전체 검토 결과

### 1-1. 환경별 연결 설정 (현재 작업 트리 기준)

| 항목 | 로컬 실행 | dev (self-hosted, `spharos` 네트워크) | prod (Backend EC2, Docker) |
|---|---|---|---|
| 앱 포트 | `SERVER_PORT` (기본 8080) | 컨테이너 8080, 호스트 8282 | 컨테이너 8080, 호스트 8282 |
| Eureka 등록 | — | `192.168.10.141:8282` (PC 고정 IP) | `BACKEND_EC2_PRIVATE_IP:8282` |
| MySQL | `.env` | `notification-mysql:3306/shop_db` | `DB_HOST:3306/shop_db` (DB EC2 내부망) |
| Redis | `.env` | `redis:6379` | `SPRING_DATA_REDIS_*` (DB EC2 내부망) |
| Kafka | `.env` | `kafka:29092` | `SPRING_KAFKA_BOOTSTRAP_SERVERS` (브로커가 내부 주소 `172.31.39.86:9092`로 광고) |
| MongoDB | `.env` | Atlas, `SPRING_MONGODB_URI`(Secret), DB `live_stream_db` | Atlas, DB `livepick_prod` |
| S3 | `.env` + `~/.aws` | **버킷·리전·자격 증명 없음** | 버킷·리전 Secret, 자격 증명은 EC2 IAM Role 가정 |

`application.yaml`은 `spring.mongodb.uri`/`database`(Boot 4 키), `representation.uuid: standard`, 환경변수 기본값 없음(MySQL·Redis·Kafka·Mongo·Eureka는 반드시 주입), `.env` 선택 로드.

### 1-2. 실제 인프라 확인 결과 (읽기 전용 GET만 사용)
- **Eureka (prod)**: 등록된 서비스는 ORDER, GATEWAY, NOTIFICATION, USER-AUTH, USER-PROFILE뿐. **shop-service는 등록돼 있지 않음** (live·product·coupon도 없음) → 운영에 Shop이 떠 있지 않음.
- **Gateway (ALB)**: `/api/v1/shop/list`, `/api/v1/seller/shops` → **404 (라우트 없음)**. `/api/v1/internal/shops/x` → 404 (외부 노출 안 됨, 정상). `/swagger-services-config`에 shop 문서 없음. Gateway 헬스 UP.
- **Kafka (prod, Kafka UI)**: 브로커 1대, `auto.create.topics.enable=true`, 기본 파티션 3. 토픽은 `payment.events` 하나, 컨슈머 그룹은 `order-service`뿐 → `shop.events`는 Shop이 처음 발행할 때 자동 생성됨.
- **Gateway 최신본 소스**: shop 라우트 여전히 `/api/v1/shops/**,/api/shop/**,/api/shops/**`. CORS `allowedOrigins: "*"`.

### 1-3. 주요 문제점
1. **Gateway 라우트 불일치** → 프론트가 Shop API를 하나도 못 씀 (실제 404 확인).
2. **팀이 바꾼 `application.yaml`에 기본값이 없어 Spring 테스트 18개가 실패**했음 (`${SPRING_MONGODB_URI}`가 그대로 접속 문자열로 들어감). CI가 이제 테스트를 돌리므로 PR이 실패했을 것 → 테스트 설정으로 해결(2절).
3. **prod `AWS_S3_REGION` Secret이 비면 서버 전체가 안 뜸** (`Region.of("")` 예외) → 코드로 방어(2절).
4. **dev compose에 S3 설정이 없음** → dev에서 업로드 URL 발급·조회 URL 발급 실패 예상 (3절).
5. **prod MySQL에 `shop_db`가 있는지 미확인**: 인프라 안내의 주요 DB 목록(user_db, notification_db, order_db, live_db)에 `shop_db`가 없음. `ddl-auto: update`는 테이블은 만들지만 DB는 만들지 않음.
6. 프론트가 호출하는 `GET /api/v1/shop/subscriptions/me`(프론트 주석상 "임시 경로")가 Shop에 없음 → 404. 경로·응답 형식 합의 필요.
7. Mongo: dev·prod 모두 live와 **같은 DB**를 씀. 컬렉션은 겹치지 않음 [확인]: live `live_reads`, `live_chat_messages`, `live_access_logs`, `user_live_states` / shop `shop_list_read`. Shop의 인덱스 생성도 `shop_list_read`에만 함.

### 1-4. 자료와 코드의 불일치
| 자료 | 코드 | 판단 |
|---|---|---|
| Mongo 메모: product·shop·shortform이 `spring.data.mongodb.uri` 사용 | shop은 이미 `spring.mongodb.uri` | shop은 해결됨. **live도 아직 `spring.mongodb.uri: ${SPRING_DATA_MONGODB_URI}`** (키는 맞고 환경변수 이름만 다름), product·shortform은 해당 팀 확인 필요 |
| 미디어 문서: 만료·파일 없음 → 409 | shop: 만료 400(SHOP40012), 파일 없음 400(SHOP40011) | 문서는 "예시"라 기존 계약 유지. 프론트는 코드(`code`)로 분기하면 영향 없음 |
| 미디어 문서: 미완료 업로드는 만료 후 정리 | shop: 정리 스케줄러 없음, 로고 교체 시 이전 S3 객체 삭제 없음 | 기능 추가 사항으로 보고만 (기존 동작 유지) |
| 미디어 문서: 요청·응답 DTO, 5분 만료, HeadObject 확인, 멱등 완료, 소유자 확인 | 모두 일치 [확인] | 정상 |
| 인프라 안내: 유저 서비스 저장소 `test-service` | shop prod compose 서비스 이름은 이제 `shop-service` (팀 수정) | 서버에 예전 `test-service`로 만든 `app-shop-service` 컨테이너가 있으면 이름 충돌 가능 (3절) |

---

## 2. 수정한 파일 (이번 작업)
| 파일 | 변경 | 이유 |
|---|---|---|
| `src/test/resources/application-test.yaml` | 테스트용 Mongo URI(`mongodb://localhost:27017`)·DB, Kafka·Redis 주소 추가 | 팀이 바꾼 `application.yaml`에 기본값이 없어 Spring 컨텍스트 테스트 18개 실패. Mongo·Kafka는 지연 연결이라 서버 없이도 컨텍스트가 뜸 |
| `src/main/java/.../config/S3Config.java` | 리전이 빈 값이면 `ap-northeast-2` 사용, 주석 보완 | Secret 미등록 시 `Region.of("")` 예외로 서버 전체 기동 실패 방지. 정상 값일 때 동작 변화 없음 |
| `src/test/java/.../config/S3ConfigTest.java` (신규) | 리전 있음·빈 값·null 테스트 | 위 변경 검증 |
| `.env.example` | 팀이 쓰는 환경변수 이름(`SPRING_MONGODB_URI`, `SPRING_MONGODB_DATABASE`, `SERVER_PORT`, `AWS_S3_*`, `AWS_PROFILE`)으로 갱신 | `application.yaml`이 `.env`를 읽으므로 로컬 실행 템플릿을 현재 설정과 맞춤 (`.env`는 커밋 제외) |
| `docs/infra-integration-review-2026-12-09.md` (신규) | 이 문서 | |

기존 API 경로·요청·응답·헤더, 미디어 업로드 흐름은 바꾸지 않음.

---

## 3. Docker 및 CI/CD 수정 필요 사항 (수정하지 않음 — 지시에 따라 보고만)

### 3-1. `docker-compose.dev.yml` — S3 설정 없음
- 문제: `AWS_S3_BUCKET`, `AWS_S3_REGION`, 자격 증명(AWS 프로필 마운트) 없음.
- 이유: yaml 기본값으로 버킷·리전은 채워지지만 자격 증명이 없어 presigned URL 서명 시 `Unable to load credentials` → 업로드 URL 발급, 로고·배너 조회 URL 발급 실패.
- 권장 (live dev compose와 같은 방식):
  ```yaml
  - AWS_S3_BUCKET=${AWS_S3_BUCKET:-app-media-storage-spharos}
  - AWS_S3_REGION=${AWS_S3_REGION:-ap-northeast-2}
  - AWS_PROFILE=${AWS_PROFILE:-livepick-dev}
  volumes:
    - ${USERPROFILE}/.aws/config:/root/.aws/config:ro
    - ${USERPROFILE}/.aws/credentials:/root/.aws/credentials:ro
  ```
- 영향: dev 배포 PC에 `livepick-dev` 프로필이 있어야 함 (live와 같은 프로필 공유).

### 3-2. `docker-compose.dev.yml` — Eureka IP 고정
- 문제: `EUREKA_INSTANCE_IP_ADDRESS=192.168.10.141`.
- 이유: self-hosted 러너 PC의 IP가 바뀌면 Gateway가 shop을 못 찾음.
- 권장: 다른 서비스와 같은 값인지 확인, 가능하면 `${DEV_HOST_IP}` 같은 환경변수로.

### 3-3. `docker-compose.prod.yml` — 컨테이너 이름 충돌 가능
- 문제: 서비스 키가 `test-service` → `shop-service`로 바뀌었는데 `container_name: app-shop-service`는 같음.
- 이유: 서버에 예전 서비스 키로 만든 컨테이너가 남아 있으면 `docker compose up`이 "이미 사용 중인 이름"으로 실패. (Eureka에 shop이 없으므로 현재 떠 있지 않을 가능성이 높음 [추정])
- 권장: 첫 배포 전에 서버에서 `docker rm -f app-shop-service` 실행하거나 워크플로 배포 단계에 추가 (dev 워크플로에는 이미 있음).

### 3-4. `docker-compose.prod.yml` — S3 자격 증명 방식 확인
- 버킷·리전만 전달. 자격 증명은 EC2 IAM Role(인스턴스 프로파일)에 S3 권한이 있어야 동작. live prod도 같은 방식 → 인프라 담당에게 Role 권한(해당 버킷 `PutObject`/`GetObject`/`HeadObject`) 확인 요청.

### 3-5. `.github/workflows/deploy-prod.yml` — Secret 확인 필요
- 사용하는 Secret: `SECRET_TOKEN`, `DOCKER_USERNAME/PASSWORD`, `EC2_SSH_KEY`, `DB_HOST`, `SPRING_DATASOURCE_*`, `SPRING_DATA_REDIS_*`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `SPRING_MONGODB_URI`, `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`, `BACKEND_EC2_PRIVATE_IP`, `AWS_S3_BUCKET`, `AWS_S3_REGION`.
- 이전 이름 `SPRING_DATA_MONGODB_URI`에서 `SPRING_MONGODB_URI`로 바뀌었으므로 **shop 저장소에 새 이름의 Secret 등록 필요** (compose가 `:?`로 막아 없으면 배포 실패).
- `.env`가 `~/apps/shop-service/.env`로 분리돼 다른 서비스 값 덮어쓰기 문제는 해결됨 (팀 수정).

### 3-6. CI (`ci.yml`) — 영향 없음
- 테스트 실행(`-x test` 제거)은 유지. 이번 테스트 설정 보완으로 외부 서비스 없이 통과 [성공, 로컬에서 CI 조건으로 확인].

### 3-7. Dockerfile — 문제 없음
- `build.gradle`에서 plain jar를 끄도록 팀이 바꿔 `COPY build/libs/*.jar`에 jar 1개만 들어감 [확인: 빌드 결과물 1개]. `EXPOSE 8080`도 `SERVER_PORT` 기본값과 일치.

---

## 4. 테스트 결과

| 항목 | 방법 | 결과 | 비고 |
|---|---|---|---|
| Gradle 전체 빌드 + 테스트 | `./gradlew clean build` (외부 Mongo·Kafka 없음) | **성공** 60개 중 57 통과, 3 건너뜀, 실패 0 | 건너뜀 3개는 Mongo 필요 통합 테스트 (아래에서 따로 실행) |
| 팀 yaml 변경 직후 테스트 | `./gradlew test` | **실패 → 수정 후 성공** | 18개 실패 원인: Mongo URI 자리표시자 미해결. 테스트 설정 보완으로 해결 |
| S3 리전 방어 | `S3ConfigTest` | **성공** 2/2 | |
| Read DB 인덱스 (실제 Mongo) | `SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests '...ShopReadDbIndexInitializerMongoIT'` | **성공** 2/2 | 로컬 Mongo의 임시 DB, 끝나고 임시 DB만 삭제 |
| Outbox → Kafka → Read DB 반영 | `...ShopReadDbKafkaSyncIT` | **성공** 1/1 | 내장 Kafka + 로컬 Mongo. 실제 팀 Kafka 아님 |
| 권한·X-Account-Id | `SellerAccountPermissionTest` | **성공** 13/13 | H2 (실제 MySQL 아님) |
| Swagger 문서 | `ApiDocsTest` | **성공** 2/2 | |
| prod Eureka 등록 | `GET http://<backend-ec2>:8761/eureka/apps` | **실패(미등록)** | shop-service가 등록돼 있지 않음 → 운영에 Shop 미배포 |
| Gateway 경유 Shop API | ALB로 `GET /api/v1/shop/list`, `/api/v1/seller/shops` | **실패 (404)** | Gateway에 shop 라우트 없음 |
| 내부 API 외부 차단 | ALB로 `GET /api/v1/internal/shops/x` | **성공 (404)** | |
| prod Kafka 상태 | Kafka UI API (읽기) | **성공(확인)** | 토픽 자동 생성 켜짐, `shop.events` 아직 없음 |
| MySQL·Redis 연결 | — | **미검증** | DB EC2는 VPC 내부망 전용, 이 PC에서 접근 불가. SSH 점프 접속은 키·인증이 필요해 하지 않음 |
| MongoDB Atlas 연결 | — | **미검증** | 안내 자료의 계정·비밀번호로 외부 서비스에 로그인하는 것은 하지 않음. 아래 명령을 직접 실행해 확인 권장 |
| S3 Presigned URL 발급·실제 업로드·조회 | — | **미검증** | 이 PC에 AWS 자격 증명(`~/.aws`) 없음. 팀 버킷에 실제 쓰기는 하지 않음 |
| 앱 실제 기동 (dev/prod 설정) | — | **미검증** | 위 인프라에 접근할 수 없어 실행하지 않음 |
| Docker 이미지 빌드·헬스체크 | — | **미검증** | Docker 파일 수정 금지 범위라 이번엔 실행하지 않음 (이전 작업에서 `wget --spider` 지원은 확인) |

직접 확인용 (본인 PC에서 실행, 값은 Secret에서):
- Atlas 접속: `mongosh "<SPRING_MONGODB_URI>" --eval "db.getSiblingDB('live_stream_db').getCollectionNames()"` → `shop_list_read`와 live 컬렉션이 따로 있는지 확인
- S3: 로컬 `.env`에 `AWS_PROFILE` 지정 후 앱 실행 → Swagger에서 업로드 URL 발급 → PUT → 완료

---

## 5. 남은 작업

### 추가 인프라 권한이 필요한 사항
- prod MySQL에 `shop_db` 데이터베이스 존재 여부·접속 계정 권한 (DB EC2 내부망)
- EC2 IAM Role의 S3 권한, S3 버킷 CORS에 프론트 origin(`https://onfrontend.vercel.app`)과 PUT 허용
- Atlas Network Access(IP 허용 목록)에 dev PC·Backend EC2 공인 IP 포함 여부

### 다른 팀원 확인이 필요한 사항
- **Gateway**: shop 라우트·공개 GET·셀러 정책 (`integration-requests-2026-12-09.md` 2절 그대로 유효)
- **프론트**: `/api/v1/shop/subscriptions/me`(임시 경로) 계약 확정 → 합의되면 Shop에 구현. 신원 헤더 직접 전송 코드 삭제
- **product**: Shop 셀러 API를 `X-User-UUID`로 직접 호출 → 내부 API 전환 (요청서 3절)
- **live**: common-core 0.3.0(STAFF), `X-Account-Id` 전환. Mongo 환경변수 이름(`SPRING_DATA_MONGODB_URI`)을 팀 표준으로 맞출지
- **product·shortform**: Mongo 속성 키가 `spring.data.mongodb.uri`면 Boot 4에서 무시되어 localhost로 붙음 (Mongo 메모 내용)

### Docker 및 CI/CD에 반영할 사항
- 3-1 dev S3 설정, 3-2 Eureka IP, 3-3 prod 첫 배포 전 기존 컨테이너 제거, 3-5 `SPRING_MONGODB_URI`·`AWS_S3_*` Secret 등록

### 추가 테스트가 필요한 사항
- Gateway 라우트 반영 후: 로그인 토큰으로 셀러 API 호출 → `sellerRole` 확인, 공개 GET 무토큰 호출
- dev 배포 후: Eureka 등록, `/actuator/health`, 쇼핑몰 변경 → Kafka UI에서 `shop.events` 메시지 → Atlas `shop_list_read` 반영
- 배포 후 Read DB 백필 1회 (`SHOP_READDB_BACKFILL_ENABLED=true` → 완료 로그 → 끄기)
- S3 실제 업로드·조회 (dev 프로필 연결 후)

---

## 6. 최종 판단
- **코드 수준**: 빌드·테스트 통과, Mongo 컬렉션 분리·이벤트 동기화·권한·Swagger는 로컬에서 검증됨. 미디어 업로드 구현은 팀 문서와 일치.
- **개발·운영 연동 준비: 아직 완료 아님.**
  - Gateway 라우트가 없어 프론트에서 호출 불가 (실제 404 확인)
  - 운영 Eureka에 Shop 미등록 (실제 확인)
  - dev S3 자격 증명 없음, prod Secret(`SPRING_MONGODB_URI`, `AWS_S3_*`)·`shop_db`·IAM 권한 미확인
  - MySQL·Redis·Atlas·S3 실제 연결은 권한 문제로 미검증
- 위 3·5절 항목이 반영되고 dev 배포 후 검증(5절 "추가 테스트")을 통과하면 연동 완료로 판단할 수 있음.
