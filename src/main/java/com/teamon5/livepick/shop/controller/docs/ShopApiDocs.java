package com.teamon5.livepick.shop.controller.docs;

// Swagger 문서에서 여러 API가 함께 쓰는 설명·예시 문구
public final class ShopApiDocs {

    public static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    // [수정 2026-12-10] 코드를 모르는 사람도 읽을 수 있게 내부 용어·오류 코드를 빼고 쉬운 말로 바꿈
    public static final String ACCOUNT_ID_DESC = "로그인한 회원의 계정 UUID. "
            + "Gateway를 거치면 액세스 토큰에서 자동으로 채워지므로 비워 둡니다. "
            + "서비스 주소로 직접 테스트할 때만 입력합니다.";

    public static final String SHOP_UUID_DESC = "쇼핑몰 UUID";
    public static final String NOTICE_UUID_DESC = "공지 UUID";
    public static final String PAGE_DESC = "페이지 번호, 0부터 시작";
    public static final String SIZE_DESC = "페이지 크기, 기본 20, 최대 100";

    public static final String SELLER_AUTH = "\n\n쇼핑몰 주인(OWNER)과 직원(STAFF)만 사용할 수 있습니다. "
            + "응답의 `sellerRole`로 요청한 사람이 주인인지 직원인지 알 수 있습니다.";

    public static final String OWNER_AUTH = "\n\n쇼핑몰 주인(OWNER)만 사용할 수 있습니다. 직원(STAFF)은 사용할 수 없습니다.";

    public static final String LOGIN_AUTH = "\n\n로그인한 회원이면 누구나 사용할 수 있습니다.";

    public static final String PUBLIC_AUTH = "\n\n로그인 없이 볼 수 있습니다. 영업 중이거나 휴업 중인 쇼핑몰만 보이고, "
            + "승인 대기·정지된 쇼핑몰은 찾을 수 없다고 응답합니다.";

    public static final String INTERNAL_AUTH = "\n\n다른 서비스가 서버끼리 호출하는 API입니다. 프론트에서는 사용하지 않습니다. "
            + "성공하면 공통 응답 형식으로 감싸지 않고 결과만 돌려줍니다.";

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
