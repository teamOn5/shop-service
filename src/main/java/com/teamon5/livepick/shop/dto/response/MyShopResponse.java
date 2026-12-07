package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;

import java.time.LocalDateTime;

// 내 쇼핑몰 목록의 쇼핑몰 한 곳
// shopAdminId는 화면의 직원 번호(staffNo)로 사용할 수 있음
public record MyShopResponse(
        Long shopAdminId,
        String shopUuid,
        String shopName,
        String shopUrl,
        String logoUrl,
        ShopStatus shopStatus,
        ShopAdminRole myRole,
        long memberCount,
        LocalDateTime joinedAt
) {

    public static MyShopResponse of(ShopAdminModel adminModel, ShopModel shopModel, String logoUrl, long memberCount) {
        return new MyShopResponse(
                adminModel.getShopAdminId(),
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopUrl(),
                logoUrl,
                shopModel.getShopStatus(),
                adminModel.getAdminRole(),
                memberCount,
                adminModel.getCreatedAt()
        );
    }
}
