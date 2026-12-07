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
        // 추가: 로고·배너 조회용 임시 URL (일정 시간 뒤 만료되므로 화면에서 저장하지 말고 그때그때 사용)
        String logoUrl,
        String bannerUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    // 수정: 로고·배너 임시 URL을 함께 받음 (URL은 Service에서 발급)
    public static ShopResponse from(ShopModel shopModel, String logoUrl, String bannerUrl) {
        return new ShopResponse(
                shopModel.getShopUuid(),
                shopModel.getShopName(),
                shopModel.getShopDescription(),
                shopModel.getShopUrl(),
                shopModel.getShopStatus(),
                shopModel.getCustomerServicePhone(),
                shopModel.getCustomerServiceEmail(),
                shopModel.getShopAddress(),
                logoUrl,
                bannerUrl,
                shopModel.getCreatedAt(),
                shopModel.getUpdatedAt()
        );
    }
}
