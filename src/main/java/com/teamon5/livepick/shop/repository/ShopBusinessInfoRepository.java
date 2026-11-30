package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;

import java.util.Optional;

public interface ShopBusinessInfoRepository {

    Optional<ShopBusinessInfoModel> findByShopId(Long shopId);

    boolean existsByBusinessNumber(String businessNumber);

    ShopBusinessInfoModel save(ShopBusinessInfoModel businessInfoModel);
}
