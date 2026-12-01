package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;

// 다른 서비스에 제공하는 쇼핑몰 식별자와 운영 상태
public record InternalShopResponse(
        String shopUuid,
        String shopName,
        ShopStatus shopStatus
) {

    public static InternalShopResponse from(ShopModel shopModel) {
        return new InternalShopResponse(
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopStatus()
        );
    }
}
