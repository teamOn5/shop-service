package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface ShopListReadRepository {

    ShopListReadModel save(ShopListReadModel shopListReadModel);

    Optional<ShopListReadModel> findByShopId(Long shopId);

    Optional<ShopListReadModel> findByShopUuid(String shopUuid);

    Page<ShopListReadModel> findAll(ShopStatus shopStatus, int page, int size);
}
