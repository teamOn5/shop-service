package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCoupon;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopCouponJpaRepository extends JpaRepository<ShopCoupon, Long> {

    Optional<ShopCoupon> findByCouponUuid(String couponUuid);

    List<ShopCoupon> findAllByShopId(Long shopId, Pageable pageable);

    long countByShopId(Long shopId);
}
