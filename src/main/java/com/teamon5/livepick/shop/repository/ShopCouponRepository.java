package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopCouponModel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShopCouponRepository {

    Optional<ShopCouponModel> findByCouponUuid(String couponUuid);

    // 수정: 수정·비활성화 작업용으로 쿠폰 행을 잠그고 조회하는 메서드 추가
    Optional<ShopCouponModel> findByCouponUuidForUpdate(String couponUuid);

    List<ShopCouponModel> findAllByShopId(Long shopId, int page, int size);

    long countByShopId(Long shopId);

    // 현재 다운로드(발급) 가능한 쿠폰 목록 조회
    List<ShopCouponModel> findIssuableByShopId(Long shopId, LocalDateTime now);

    // 수정: 현재 다운로드(발급) 가능한 쿠폰 개수 조회 추가
    long countIssuableByShopId(Long shopId, LocalDateTime now);

    ShopCouponModel save(ShopCouponModel couponModel);
}