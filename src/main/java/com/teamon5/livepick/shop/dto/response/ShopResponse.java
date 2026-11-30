package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;

import java.time.LocalDateTime;

public record ShopResponse(
        String shopUuid,
        String shopName,
        String shopDescription,
        String shopUrl,
        ShopStatus shopStatus,
        String customerServicePhone,
        String customerServiceEmail,
        String shopAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ShopResponse from(ShopModel shopModel) {
        return new ShopResponse(
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopDescription(),
                shopModel.getShopUrl(),
                shopModel.getShopStatus(),
                shopModel.getCustomerServicePhone(),
                shopModel.getCustomerServiceEmail(),
                shopModel.getShopAddress(),
                shopModel.getCreatedAt(),
                shopModel.getUpdatedAt()
        );
    }
}
