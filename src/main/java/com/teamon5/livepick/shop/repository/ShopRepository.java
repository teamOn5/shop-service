package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopModel;

import java.util.Optional;

public interface ShopRepository {

    Optional<ShopModel> findByShopUuid(String shopUuid);

    // 수정: 수정 작업용으로 쇼핑몰 행을 잠그고 조회하는 메서드 추가
    Optional<ShopModel> findByShopUuidForUpdate(String shopUuid);

    ShopModel save(ShopModel shopModel);
}
