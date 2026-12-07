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

    // 수정: Read DB에는 S3 objectKey만 있으므로 Service에서 발급한 임시 URL을 함께 받음
    public static ShopListReadResponse from(ShopListReadModel shopListReadModel, String logoUrl, String bannerUrl) {
        return new ShopListReadResponse(
                shopListReadModel.getShopId(),
                shopListReadModel.getShopUuid(),
                shopListReadModel.getShopName(),
                shopListReadModel.getShopDescription(),
                shopListReadModel.getShopStatus(),
                logoUrl,
                bannerUrl,
                shopListReadModel.getCategoryList(),
                shopListReadModel.getProductCount(),
                shopListReadModel.getLikeCount(),
                shopListReadModel.getSubscriberCount(),
                shopListReadModel.getUpdatedAt()
        );
    }
}
