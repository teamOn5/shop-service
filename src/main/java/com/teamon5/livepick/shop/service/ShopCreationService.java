package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCreateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCreateResponse;
import com.teamon5.livepick.shop.dto.response.ShopUrlAvailabilityResponse;

public interface ShopCreationService {

    // 쇼핑몰 개설 신청 (만든 사람이 오너)
    ShopCreateResponse createShop(String userUuid, ShopCreateRequest request);

    // 쇼핑몰 URL 사용 가능 여부
    ShopUrlAvailabilityResponse checkShopUrl(String shopUrl);
}
