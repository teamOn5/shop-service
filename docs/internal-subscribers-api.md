# 내부 API: 쇼핑몰 구독자 목록 조회 (2026-12-10 추가)

다른 백엔드 서비스가 OpenFeign으로 호출하는 서버 간 API입니다. 프론트와 Gateway에서는 쓰지 않습니다.

## 1. 요청

| 항목 | 값 |
|---|---|
| Method | `GET` |
| URL | `/api/v1/internal/shops/{shopUuid}/subscribers` |
| 서비스 이름 (Eureka) | `shop-service` |
| `shopUuid` (경로) | 쇼핑몰 UUID |
| `page` (쿼리, 선택) | 페이지 번호. 0부터 시작, 기본 0 |
| `size` (쿼리, 선택) | 페이지 크기. 기본 20, 1~100 |

- 판매자 로그인 정보나 `X-Account-Id`는 필요 없습니다. 판매자 권한(OWNER/STAFF)도 확인하지 않습니다.
- 데이터는 MySQL `shop_subscription`에서 구독 중(`is_active = true`)인 회원만 가져옵니다.
- 정렬은 최근 구독순입니다(구독 일시 역순, 같으면 구독 ID 역순). 재구독하면 그 시점이 구독 일시가 됩니다.
- 삭제된 쇼핑몰만 404로 처리합니다. 승인 대기·휴업·정지 상태 쇼핑몰도 조회됩니다(판매자 API와 같은 규칙).

## 2. 응답

성공하면 공통 `ApiResponse`로 감싸지 않고 본문만 돌려줍니다(기존 내부 API와 같은 규칙).

### 200 (테스트에서 실제로 받은 응답)

```json
{"content":[{"subscriberUuid":"c899843c-3014-420c-866e-9e88f6600f89","subscribedAt":"2026-12-10T21:17:25.533033"}],"page":{"size":20,"number":0,"totalElements":1,"totalPages":1}}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| `content[].subscriberUuid` | String | 구독한 회원의 계정 UUID |
| `content[].subscribedAt` | String (LocalDateTime, 시간대 없음, 서버 시각 KST) | 구독(재구독) 일시 |
| `page.size` | int | 요청한 페이지 크기 |
| `page.number` | int | 현재 페이지 번호 (0부터) |
| `page.totalElements` | long | 구독 중인 전체 회원 수 |
| `page.totalPages` | int | 전체 페이지 수 |

- 구독자가 없으면 `content`는 빈 배열이고 `totalElements`는 0입니다(오류 아님).
- 마지막 페이지를 넘는 `page`를 보내도 200과 빈 `content`를 돌려줍니다.
- 회원 이름·프로필 이미지는 없습니다. 필요하면 회원 서비스에서 `subscriberUuid`로 조회하세요.

### 실패 (공통 에러 형식)

| 상태 | code | 상황 |
|---|---|---|
| 400 | `SHOP40013` | `page`가 0 미만 |
| 400 | `SHOP40014` | `size`가 1 미만이거나 100 초과 |
| 400 | 공통 에러 코드 | `page`·`size`가 숫자가 아님 (코드 값은 테스트에서 확인하지 않음) |
| 401 | `COMMON4010` | 내부 토큰이 없거나 잘못됨 (ENFORCE 모드일 때만, 아래 3번 참고) |
| 404 | `SHOP4040` | 없는 쇼핑몰이거나 삭제된 쇼핑몰 |

```json
{"status":404,"code":"SHOP4040","message":"존재하지 않는 쇼핑몰입니다.","data":null,"errors":null,"timestamp":"2026-12-10T12:17:25.278Z"}
```

## 3. 내부 인증 (common-auth 0.3.0)

| 항목 | 값 |
|---|---|
| 헤더 이름 | `X-Internal-Token` |
| 값 형식 | `v1.{발급시각}.{HMAC-SHA256 서명}` (common-auth `InternalToken`이 만듦) |
| 비밀 키 | 환경변수 `INTERNAL_TOKEN_SECRET` (Gateway·Shop과 같은 값, 32바이트 이상) |
| 유효 시간 | 발급 후 60초 (`common.auth.internal-token.max-skew`) |

- 토큰은 직접 만들지 말고 common-auth가 제공하는 `InternalTokenFeignInterceptor`를 Feign 클라이언트에 붙이면 요청마다 자동으로 서명합니다.
- 사용자 요청을 처리하는 중에 호출하면 인터셉터가 현재 사용자의 `X-Account-Id`·`X-User-Role`을 함께 넣고 서명합니다. 이 API는 계정 헤더가 있어도 없어도 똑같이 동작합니다.
- 비밀 키가 설정되지 않은 서비스는 토큰을 붙이지 않습니다.

### Shop 서비스의 검증 모드 (`common.auth.internal-token.mode`)

| 모드 | 토큰 없음·잘못된 토큰 |
|---|---|
| `LOG` (현재 기본값) | 로그만 남기고 통과 (200) |
| `ENFORCE` | 401 `COMMON4010`으로 차단 |

현재 Shop 설정 기본값은 `LOG`입니다. 그래서 DEV에서는 토큰 없이 호출해도 200이 나옵니다. 차단 동작은 테스트(ENFORCE 설정)에서만 확인했습니다. 운영 전환 시점은 팀에서 정합니다.

## 4. 호출하는 서비스 예시 (참고용, Shop에는 Feign Client 없음)

```java
// @Configuration을 붙이지 않음 (이 Feign 클라이언트에만 적용)
public class InternalFeignConfig {
    @Bean
    InternalTokenFeignInterceptor internalTokenFeignInterceptor(InternalTokenSigner signer) {
        return new InternalTokenFeignInterceptor(signer);
    }
}

@FeignClient(name = "shop-service", contextId = "shopSubscriberClient", configuration = InternalFeignConfig.class)
public interface ShopSubscriberClient {

    @GetMapping("/api/v1/internal/shops/{shopUuid}/subscribers")
    ShopSubscriberPage getSubscribers(
            @PathVariable("shopUuid") String shopUuid,
            @RequestParam("page") int page,
            @RequestParam("size") int size);
}

public record ShopSubscriberPage(List<Subscriber> content, PageInfo page) {
    public record Subscriber(String subscriberUuid, LocalDateTime subscribedAt) {}
    public record PageInfo(int size, int number, long totalElements, int totalPages) {}
}
```

- `@PathVariable`·`@RequestParam`에는 이름을 꼭 적으세요(컴파일 옵션에 따라 이름을 못 찾을 수 있음).
- 전체 구독자를 모두 받으려면 `size=100`으로 `page`를 0부터 `totalPages - 1`까지 반복합니다.
- 응답은 `ApiResponse`로 감싸지 않으므로 `ApiResponse<...>`로 받으면 값이 비어 있습니다.

## 5. 관련 코드

- Controller: `InternalShopController#getSubscribers`
- 재사용: `ShopSubscriptionService#getSubscribers`(판매자 API와 같은 Service), `ShopSubscriptionRepository#findActiveByShopId`·`countActiveByShopId`, `ShopSubscriberResponse`
- 테스트: `InternalShopSubscribersIntegrationTest`(실제 Spring 컨텍스트, H2, ENFORCE), `InternalShopControllerTest`
