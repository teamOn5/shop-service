package com.teamon5.livepick.shop.dto.response;

// 쇼핑몰 URL 사용 가능 여부
public record ShopUrlAvailabilityResponse(
        String shopUrl,
        boolean available
) {
}
