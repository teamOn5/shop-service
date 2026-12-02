package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCoupon;
import com.teamon5.livepick.shop.model.ShopCouponModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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

    // 수정: 수정·비활성화 작업용으로 쿠폰 행을 잠그고 조회
    @Override
    public Optional<ShopCouponModel> findByCouponUuidForUpdate(String couponUuid) {
        return shopCouponJpaRepository.findByCouponUuidForUpdate(couponUuid)
                .map(ShopCoupon::toModel);
    }

    // 쇼핑몰 쿠폰 목록 조회 (최신 등록순)
    @Override
    public List<ShopCouponModel> findAllByShopId(Long shopId, int page, int size) {
        // 등록일이 같을 때도 페이지 간 순서가 바뀌지 않도록 쿠폰 ID를 보조 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("couponId")
        );
        PageRequest pageRequest = PageRequest.of(page, size, sort);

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

    // 현재 다운로드(발급) 가능한 쿠폰 목록 조회
    @Override
    public List<ShopCouponModel> findIssuableByShopId(Long shopId, LocalDateTime now) {
        return shopCouponJpaRepository.findIssuableByShopId(shopId, now)
                .stream()
                .map(ShopCoupon::toModel)
                .toList();
    }

    // 수정: 현재 다운로드(발급) 가능한 쿠폰 개수 조회
    @Override
    public long countIssuableByShopId(Long shopId, LocalDateTime now) {
        return shopCouponJpaRepository.countIssuableByShopId(shopId, now);
    }

    // 쿠폰 저장
    @Override
    public ShopCouponModel save(ShopCouponModel couponModel) {
        ShopCoupon savedCoupon = shopCouponJpaRepository.save(ShopCoupon.from(couponModel));

        return savedCoupon.toModel();
    }
}