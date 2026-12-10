package com.teamon5.livepick.shop.controller.docs;

// Swagger 문서에서 여러 API가 함께 쓰는 설명·예시 문구
public final class ShopApiDocs {

    public static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    public static final String ACCOUNT_ID_DESC = "로그인 계정 ID (auth 계정 UUID). "
            + "Gateway가 JWT의 sub를 꺼내 넣어 주므로 프론트는 보내지 않습니다. "
            + "Swagger나 서비스 포트로 직접 테스트할 때만 직접 입력합니다. "
            + "없거나 UUID 형식이 아니면 common-auth 필터가 401(COMMON4010)로 응답합니다";

    public static final String SHOP_UUID_DESC = "쇼핑몰 UUID";
    public static final String NOTICE_UUID_DESC = "공지 UUID";
    public static final String PAGE_DESC = "페이지 번호 (0부터, 기본 0)";
    public static final String SIZE_DESC = "페이지 크기 (1~100, 기본 20)";

    public static final String SELLER_AUTH = "\n\n**권한**: 로그인(SELLER) + 해당 쇼핑몰의 OWNER 또는 STAFF "
            + "(활성 상태이고 삭제되지 않은 관리자). 다른 쇼핑몰 계정·삭제·정지된 직원은 403(SHOP4030)."
            + "\n\n응답 `data.sellerRole`에 요청자의 역할(OWNER / STAFF)이 담기며, `data.data`가 실제 내용입니다.";

    public static final String OWNER_AUTH = "\n\n**권한**: 로그인(SELLER) + 해당 쇼핑몰 **OWNER 전용**. "
            + "STAFF는 403(SHOP4031), 관리자가 아니면 403(SHOP4030).";

    public static final String LOGIN_AUTH = "\n\n**권한**: 로그인한 계정이면 누구나 (쇼핑몰 관리자일 필요 없음).";

    public static final String PUBLIC_AUTH = "\n\n**권한**: 공개 (로그인 불필요). 영업(ACTIVE)·휴업(INACTIVE) 쇼핑몰만 조회되고 "
            + "승인 대기·정지 쇼핑몰은 404(SHOP4040)로 응답합니다.";

    public static final String INTERNAL_AUTH = "\n\n**호출**: 서비스 간 FeignClient 전용 (Gateway로 외부에 노출하지 않음). 요청 헤더 없음."
            + "\n\n**응답 형식**: 성공은 ApiResponse로 감싸지 않은 본문만, 실패는 ApiResponse 에러 형식 + HTTP 상태 코드.";

    // 공통 에러 응답 예시 (common-web ApiResponse)
    public static final String ERROR_400_HEADER = """
            {"status":400,"code":"COMMON4000","message":"필수 계정 식별 헤더(X-Account-Id)가 누락되었습니다.",\
            "data":null,"errors":[{"field":"X-Account-Id","value":null,"reason":"필수 헤더입니다."}],\
            "timestamp":"2026-12-09T09:00:00.000Z"}""";

    // common-auth 접근 규칙(AccessRuleFilter)이 로그인 정보가 없을 때 직접 쓰는 응답
    public static final String ERROR_401_LOGIN = """
            {"status":401,"code":"COMMON4010","message":"로그인이 필요합니다.",\
            "data":null,"errors":null,"timestamp":"2026-12-09T09:00:00.000Z"}""";

    public static final String ERROR_403_NOT_ADMIN = """
            {"status":403,"code":"SHOP4030","message":"쇼핑몰 관리자 정보를 찾을 수 없습니다.",\
            "data":null,"errors":null,"timestamp":"2026-12-09T09:00:00.000Z"}""";

    public static final String ERROR_403_OWNER_ONLY = """
            {"status":403,"code":"SHOP4031","message":"쇼핑몰 오너만 사용할 수 있는 기능입니다.",\
            "data":null,"errors":null,"timestamp":"2026-12-09T09:00:00.000Z"}""";

    public static final String ERROR_404_SHOP = """
            {"status":404,"code":"SHOP4040","message":"존재하지 않는 쇼핑몰입니다.",\
            "data":null,"errors":null,"timestamp":"2026-12-09T09:00:00.000Z"}""";

    private ShopApiDocs() {
    }
}
