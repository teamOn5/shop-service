
# API · 에러 · 통신 규칙

## REST API

- RESTful하게 설계하고, 리소스 이름은 복수형 명사를 사용한다.
- 요청과 응답은 DTO를 사용한다.
- DTO는 `Request`와 `Response`로 구분한다.
- 응답은 공통 모듈의 `ApiResponses`를 사용하여 `ResponseEntity<ApiResponse<T>>`로 반환한다.
- HTTP 상태 코드와 응답 body의 `status`가 일치하도록 한다.
- 페이지네이션은 페이지 번호 0부터 시작하며, 기본 크기는 20이다.
- 페이지네이션에는 공통 모듈의 `PageConstants`와 `PageResult<T>` 또는 `CursorResult<T>`를 사용한다.
- 공통 모듈이 제공하는 기능은 서비스 내부에 중복 구현하지 않는다.

### 경로 규칙

| 구분 | 경로 | Controller 예시 |
|---|---|---|
| SHOP API | `/api/v1/shops/**` | `ShopController` |
| 내부 API | `/internal/v1/shops/**` | `InternalShopController` |

- SHOP API는 SHOP 서비스에서 담당하는 SHOP 관리 기능을 제공한다.
- 내부 API는 다른 서비스와의 통신이 필요한 경우에만 작성한다.
- 내부 API는 Gateway를 통해 외부에 노출하지 않는 것을 전제로 한다.
- Controller는 HTTP 요청과 응답을 처리한다.
- 비즈니스 로직은 Service에 작성한다.
- Controller에서 Repository를 직접 호출하지 않는다.
- API 경로는 확정된 API 명세와 Gateway 설정을 기준으로 작성한다.
- API 문서 경로는 기존 프로젝트의 springdoc 및 Gateway 설정을 확인한 후 사용한다.

## 에러 처리

- 비즈니스 예외는 공통 모듈의 `BusinessException`을 사용한다.
- 공통 상황에는 `CommonErrorCode`를 사용한다.
- SHOP 서비스 전용 에러가 필요한 경우 `ShopErrorCode` enum을 생성한다.
- `ShopErrorCode`는 공통 모듈의 `ErrorCode`를 구현한다.
- 전용 에러 코드는 실제 필요한 시점에 정의한다.

### SHOP 에러 코드 규칙

- 상수명은 대문자 SNAKE_CASE를 사용한다.
- 에러 코드는 `SHOP` + HTTP 상태 코드 3자리 + 순번 1자리 형식을 사용한다.
- 예시: `SHOP4040`(NOT_FOUND), `SHOP4090`(CONFLICT)
- 코드에 포함된 HTTP 상태 코드와 `status()` 반환값은 일치해야 한다.
- `status()`는 400~599 범위로 작성한다.
- 에러 코드는 중복되지 않아야 한다.
- `ErrorCodeValidator.validate(ShopErrorCode.values())`로 검증한다.

### 예외 응답

- `BusinessException`의 `detail`은 로그 확인을 위한 상세 정보로 사용한다.
- 사용자에게 반환하는 메시지는 `errorCode.message()`를 사용한다.
- 잘못된 입력, 권한 문제, 외부 서비스 오류 등 공통 상황에는 `CommonErrorCode`를 우선 사용한다.
- 공통 모듈의 `GlobalExceptionHandler`는 자동 설정으로 등록된다.
- 서비스 내부에 동일한 예외를 처리하는 `@RestControllerAdvice`를 만들지 않는다.

## 내부 API / FeignClient

- 서비스 간 통신이 필요한 경우에만 내부 API 또는 FeignClient를 사용한다.
- 다른 서비스의 API 명세를 먼저 확인한 후 호출한다.
- 다른 서비스의 Entity, Repository 또는 DB에 직접 접근하지 않는다.
- FeignClient는 실제 통신이 필요한 기능에 한해 작성한다.
- FeignClient가 필요한 경우 기존 `ShopServiceApplication`의 설정을 확인한다.
- 호출 대상은 Eureka에 등록된 서비스 이름을 사용한다.
- 내부 API의 요청과 응답은 공통 응답 형식을 사용한다.
- 통신 방식이나 에러 전파 방식이 정해지지 않은 경우 임의로 구현하지 않고 개발자에게 확인한다.

## 저장소 역할

| 저장소 | 용도 |
|---|---|
| MySQL (JPA) | SHOP 서비스의 영속 데이터 |

- SHOP 서비스의 기본 저장소는 MySQL이다.
- Entity와 Repository는 확정된 DB 명세를 기준으로 작성한다.
- DB 명세에 없는 테이블, 컬럼, 관계를 임의로 추가하거나 변경하지 않는다.
- 다른 서비스가 소유한 데이터는 해당 서비스의 API를 통해 필요한 정보만 조회한다.
- Redis, MongoDB 등 추가 저장소가 필요한 경우 개발자에게 먼저 확인한다.

## 서비스 범위

- SHOP 서비스는 담당 범위에 포함된 SHOP 관리 기능만 구현한다.
- 확정된 DB 명세와 API 명세를 기준으로 개발한다.
- SHOP 관리자 및 소유자 관리 기능은 담당 범위에 포함하지 않는다.
- 사용자 대시보드 기능은 담당 범위에 포함하지 않는다.
- PRODUCT 서비스의 기능은 현재 개발 범위에 포함하지 않는다.
- 주문, 결제, 배송, 정산, 통계 기능은 구현하지 않는다.
- LIVE 및 숏폼 관리 기능은 구현하지 않는다.
- 담당 범위가 불명확한 기능은 임의로 구현하지 않고 개발자에게 확인한다.
