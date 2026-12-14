package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopModel;

public record ShopCustomerServiceResponse(
        String shopUuid,
        String customerServicePhone,
        String customerServiceEmail
) {

    public static ShopCustomerServiceResponse from(ShopModel shopModel) {
        return new ShopCustomerServiceResponse(
                shopModel.getShopUuid(),
                shopModel.getCustomerServicePhone(),
                shopModel.getCustomerServiceEmail()
        );
    }
}
