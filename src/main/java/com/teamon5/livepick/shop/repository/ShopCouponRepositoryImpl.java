package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCoupon;
import com.teamon5.livepick.shop.model.ShopCouponModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopCouponRepositoryImpl implements ShopCouponRepository {

    private final ShopCouponJpaRepository shopCouponJpaRepository;

    // 쿠폰 UUID로 조회
    @Override
    public Optional<ShopCouponModel> findByCouponUuid(String couponUuid) {
        return shopCouponJpaRepository.findByCouponUuid(couponUuid)
                .map(ShopCoupon::toModel);
    }

    // 쇼핑몰 쿠폰 목록 조회 (최신 등록순)
    @Override
    public List<ShopCouponModel> findAllByShopId(Long shopId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        return shopCouponJpaRepository.findAllByShopId(shopId, pageRequest)
                .stream()
                .map(ShopCoupon::toModel)
                .toList();
    }

    // 쇼핑몰 쿠폰 전체 개수 조회
    @Override
    public long countByShopId(Long shopId) {
        return shopCouponJpaRepository.countByShopId(shopId);
    }

    // 쿠폰 저장
    @Override
    public ShopCouponModel save(ShopCouponModel couponModel) {
        ShopCoupon savedCoupon = shopCouponJpaRepository.save(ShopCoupon.from(couponModel));

        return savedCoupon.toModel();
    }
}
