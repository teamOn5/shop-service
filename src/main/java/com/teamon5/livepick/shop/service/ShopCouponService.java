package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.DiscountType;
import com.teamon5.livepick.shop.model.ShopCouponModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCouponService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ShopService shopService;
    private final ShopCouponRepository shopCouponRepository;

    // 쿠폰 등록 (일반 쿠폰, 라이브 쿠폰)
    @Transactional
    public ShopCouponModel createCoupon(
            String shopUuid,
            String couponName,
            String couponDescription,
            DiscountType discountType,
            BigDecimal discountAmount,
            BigDecimal discountRate,
            BigDecimal maxDiscountAmount,
            BigDecimal minimumOrderAmount,
            Integer requiredLiveViewerCount,
            Integer totalQuantity,
            Integer perUserLimit,
            LocalDateTime startAt,
            LocalDateTime endAt
    ) {
        ShopModel shopModel = shopService.getShop(shopUuid);

        ShopCouponModel couponModel = ShopCouponModel.create(
                shopModel.getShopId(),
                couponName,
                couponDescription,
                discountType,
                discountAmount,
                discountRate,
                maxDiscountAmount,
                minimumOrderAmount,
                requiredLiveViewerCount,
                totalQuantity,
                perUserLimit,
                startAt,
                endAt
        );

        return shopCouponRepository.save(couponModel);
    }

    // 쇼핑몰 쿠폰 목록 조회 (최신 등록순)
    public Page<ShopCouponModel> getCoupons(String shopUuid, int page, int size) {
        validatePageRequest(page, size);

        ShopModel shopModel = shopService.getShop(shopUuid);

        List<ShopCouponModel> coupons = shopCouponRepository.findAllByShopId(shopModel.getShopId(), page, size);
        long totalCount = shopCouponRepository.countByShopId(shopModel.getShopId());

        return new PageImpl<>(coupons, PageRequest.of(page, size), totalCount);
    }

    private void validatePageRequest(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("페이지 번호는 0 이상이어야 합니다.");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("페이지 크기는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }
    }
}
