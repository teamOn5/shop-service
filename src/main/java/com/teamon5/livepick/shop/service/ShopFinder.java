package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// 여러 Service에서 공통으로 사용하는 쇼핑몰 조회
@Component
@RequiredArgsConstructor
public class ShopFinder {

    private final ShopRepository shopRepository;

    // 삭제되지 않은 쇼핑몰 조회
    public ShopModel getShop(String shopUuid) {
        return shopRepository.findByShopUuid(shopUuid)
                .filter(shopModel -> !shopModel.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쇼핑몰입니다."));
    }
}
