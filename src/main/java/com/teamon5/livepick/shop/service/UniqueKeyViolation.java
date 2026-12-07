package com.teamon5.livepick.shop.service;

import org.springframework.dao.DataIntegrityViolationException;

// DB UNIQUE 제약 이름과, 저장 중 UNIQUE 위반이 났을 때 어느 제약인지 확인하는 도구
// 코드에서 먼저 중복을 확인하지만, 동시에 들어온 요청은 DB UNIQUE가 최종으로 막음
public final class UniqueKeyViolation {

    public static final String SHOP_URL = "uk_shop_shop_url";
    public static final String BUSINESS_NUMBER = "uk_shop_business_info_business_number";
    public static final String INVITE_CODE = "uk_shop_invitation_invite_code";

    private UniqueKeyViolation() {
    }

    // DB마다 에러 메시지 형식이 달라서 원인 메시지 전체에서 제약 이름을 찾음 (대소문자 무시)
    public static boolean matches(DataIntegrityViolationException exception, String uniqueKeyName) {
        String keyName = uniqueKeyName.toLowerCase();

        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null && cause.getMessage().toLowerCase().contains(keyName)) {
                return true;
            }
        }

        return false;
    }
}
