package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminRole;

// [내부] 쇼핑몰 관리자 권한 조회 응답 (live·order 서비스 계약: {"shopRole":"OWNER"})
public record ShopPermissionResponse(
        ShopAdminRole shopRole
) {
}
