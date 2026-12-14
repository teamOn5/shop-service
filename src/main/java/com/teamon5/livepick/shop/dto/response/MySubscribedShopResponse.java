package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;

import java.time.LocalDateTime;

// 추가: 내 구독 쇼핑몰 목록의 한 항목 (shop-service가 가진 정보만 담음)
// 카테고리·다음 라이브·최근 상품은 다른 서비스 소유라 담지 않음 → 프론트가 각 서비스에서 조회
public record MySubscribedShopResponse(
        String shopUuid,
        String shopName,
        String shopDescription,
        String logoUrl,
        ShopStatus shopStatus,
        long subscriberCount,
        LocalDateTime subscribedAt
) {

    public static MySubscribedShopResponse of(
            ShopModel shopModel,
            String logoUrl,
            long subscriberCount,
            LocalDateTime subscribedAt
    ) {
        return new MySubscribedShopResponse(
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopDescription(),
                logoUrl,
                shopModel.getShopStatus(),
                subscriberCount,
                subscribedAt
        );
    }
}
