package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopModel;

import java.util.Optional;

public interface ShopRepository {

    Optional<ShopModel> findByShopUuid(String shopUuid);

    ShopModel save(ShopModel shopModel);
}
