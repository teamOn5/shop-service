package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopAdminRole;

public interface ShopAdminService {

    // 요청한 사용자의 쇼핑몰 관리자 역할(OWNER, STAFF) 조회
    ShopAdminRole getSellerRole(String shopUuid, String userUuid);
}
