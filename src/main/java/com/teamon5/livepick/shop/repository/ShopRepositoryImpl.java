package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.Shop;
import com.teamon5.livepick.shop.model.ShopModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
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

    // 추가: 쇼핑몰 ID로 행을 잠그고 조회
    @Override
    public Optional<ShopModel> findByShopIdForUpdate(Long shopId) {
        return shopJpaRepository.findByShopIdForUpdate(shopId)
                .map(Shop::toModel);
    }

    // 추가: 여러 쇼핑몰을 한 번에 조회
    @Override
    public List<ShopModel> findAllByShopIds(Collection<Long> shopIds) {
        if (shopIds.isEmpty()) {
            return List.of();
        }

        return shopJpaRepository.findAllById(shopIds).stream()
                .map(Shop::toModel)
                .toList();
    }

    // 쇼핑몰 저장
    @Override
    public ShopModel save(ShopModel shopModel) {
        Shop savedShop = shopJpaRepository.save(Shop.from(shopModel));

        return savedShop.toModel();
    }
}
