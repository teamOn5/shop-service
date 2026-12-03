package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ShopListReadResponse(
        Long shopId,
        String shopUuid,
        String shopName,
        String shopDescription,
        ShopStatus shopStatus,
        String logoUrl,
        String bannerUrl,
        List<String> categoryList,
        Long productCount,
        Long likeCount,
        Long subscriberCount,
        LocalDateTime updatedAt
) {

    public static ShopListReadResponse from(ShopListReadModel shopListReadModel) {
        return new ShopListReadResponse(
                shopListReadModel.getShopId(),
                shopListReadModel.getShopUuid(),
                shopListReadModel.getShopName(),
                shopListReadModel.getShopDescription(),
                shopListReadModel.getShopStatus(),
                shopListReadModel.getLogoUrl(),
                shopListReadModel.getBannerUrl(),
                shopListReadModel.getCategoryList(),
                shopListReadModel.getProductCount(),
                shopListReadModel.getLikeCount(),
                shopListReadModel.getSubscriberCount(),
                shopListReadModel.getUpdatedAt()
        );
    }
}
