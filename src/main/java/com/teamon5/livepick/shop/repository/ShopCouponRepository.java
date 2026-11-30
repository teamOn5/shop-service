package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopCouponModel;

import java.util.List;
import java.util.Optional;

public interface ShopCouponRepository {

    Optional<ShopCouponModel> findByCouponUuid(String couponUuid);

    List<ShopCouponModel> findAllByShopId(Long shopId, int page, int size);

    long countByShopId(Long shopId);

    ShopCouponModel save(ShopCouponModel couponModel);
}
