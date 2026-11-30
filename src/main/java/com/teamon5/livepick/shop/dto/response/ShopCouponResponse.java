package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.DiscountType;
import com.teamon5.livepick.shop.model.ShopCouponModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShopCouponResponse(
        String couponUuid,
        String couponName,
        String couponDescription,
        boolean liveCoupon,
        DiscountType discountType,
        BigDecimal discountAmount,
        BigDecimal discountRate,
        BigDecimal maxDiscountAmount,
        BigDecimal minimumOrderAmount,
        Integer requiredLiveViewerCount,
        Integer totalQuantity,
        Integer issuedQuantity,
        Integer perUserLimit,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Boolean isActive,
        LocalDateTime createdAt
) {

    public static ShopCouponResponse from(ShopCouponModel couponModel) {
        return new ShopCouponResponse(
                couponModel.getCouponUuid(),
                couponModel.getCouponName(),
                couponModel.getCouponDescription(),
                couponModel.isLiveCoupon(),
                couponModel.getDiscountType(),
                couponModel.getDiscountAmount(),
                couponModel.getDiscountRate(),
                couponModel.getMaxDiscountAmount(),
                couponModel.getMinimumOrderAmount(),
                couponModel.getRequiredLiveViewerCount(),
                couponModel.getTotalQuantity(),
                couponModel.getIssuedQuantity(),
                couponModel.getPerUserLimit(),
                couponModel.getStartAt(),
                couponModel.getEndAt(),
                couponModel.getIsActive(),
                couponModel.getCreatedAt()
        );
    }
}
