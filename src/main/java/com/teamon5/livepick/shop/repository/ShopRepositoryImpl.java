package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.Shop;
import com.teamon5.livepick.shop.model.ShopModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopRepositoryImpl implements ShopRepository {

    private final ShopJpaRepository shopJpaRepository;

    // 쇼핑몰 UUID로 조회
    @Override
    public Optional<ShopModel> findByShopUuid(String shopUuid) {
        return shopJpaRepository.findByShopUuid(shopUuid)
                .map(Shop::toModel);
    }

    // 수정: 수정 작업용으로 쇼핑몰 행을 잠그고 조회
    @Override
    public Optional<ShopModel> findByShopUuidForUpdate(String shopUuid) {
        return shopJpaRepository.findByShopUuidForUpdate(shopUuid)
                .map(Shop::toModel);
    }

    // 쇼핑몰 저장
    @Override
    public ShopModel save(ShopModel shopModel) {
        Shop savedShop = shopJpaRepository.save(Shop.from(shopModel));

        return savedShop.toModel();
    }
}
