package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;

// 쇼핑몰 개설 신청 결과 (오너에게 직원 초대코드도 함께 발급)
public record ShopCreateResponse(
        String shopUuid,
        String shopName,
        ShopStatus shopStatus,
        String invitationCode
) {

    public static ShopCreateResponse of(ShopModel shopModel, String invitationCode) {
        return new ShopCreateResponse(
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopStatus(),
                invitationCode
        );
    }
}
