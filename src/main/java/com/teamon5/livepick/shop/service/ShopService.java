package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 수정: 쇼핑몰 조회 및 정보 수정 로직 구현
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopService {

    private final ShopRepository shopRepository;

    // 쇼핑몰 정보 조회
    public ShopModel getShop(String shopUuid) {
        return findShop(shopUuid);
    }

    // 쇼핑몰 기본 정보 수정
    @Transactional
    public ShopModel updateShopInfo(
            String shopUuid,
            String shopName,
            String shopDescription,
            String shopUrl,
            String shopAddress
    ) {
        ShopModel shopModel = findShop(shopUuid);

        shopModel.updateInfo(shopName, shopDescription, shopUrl, shopAddress);

        return shopRepository.save(shopModel);
    }

    // 삭제되지 않은 쇼핑몰 조회
    private ShopModel findShop(String shopUuid) {
        ShopModel shopModel = shopRepository.findByShopUuid(shopUuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쇼핑몰입니다."));

        if (shopModel.isDeleted()) {
            throw new IllegalArgumentException("존재하지 않는 쇼핑몰입니다.");
        }

        return shopModel;
    }
}
