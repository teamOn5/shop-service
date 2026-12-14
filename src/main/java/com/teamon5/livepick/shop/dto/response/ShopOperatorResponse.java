package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;

// [내부] 쇼핑몰 관리자(오너·직원) 목록 항목
// accountId: 관리자 계정 ID (auth 계정 UUID = Gateway X-Account-Id, DB 컬럼 shop_admin.user_uuid 값 그대로)
public record ShopOperatorResponse(
        Long shopAdminId,
        Long shopId,
        String shopUuid,
        String accountId,
        ShopAdminRole adminRole
) {

    public static ShopOperatorResponse of(String shopUuid, ShopAdminModel adminModel) {
        return new ShopOperatorResponse(
                adminModel.getShopAdminId(),
                adminModel.getShopId(),
                shopUuid,
                adminModel.getUserUuid(),
                adminModel.getAdminRole()
        );
    }
}
