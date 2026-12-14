package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import java.util.List;
import com.teamon5.livepick.shop.model.ShopAdminRole;

public interface ShopAdminService {

    // 요청한 사용자의 쇼핑몰 관리자 역할(OWNER, STAFF) 조회
    ShopAdminRole getSellerRole(String shopUuid, String userUuid);

    // 추가: 오너 전용 기능용 - 요청자가 오너가 아니면 예외
    ShopAdminRole getOwnerRole(String shopUuid, String userUuid);

    // 추가: [내부] 쇼핑몰 관리자(오너·직원) 목록
    List<ShopOperatorResponse> getOperators(String shopUuid);
}
