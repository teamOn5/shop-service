package com.teamon5.livepick.shop.dto.request;

import com.teamon5.livepick.shop.model.DiscountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShopCouponCreateRequest(

        @NotBlank(message = "쿠폰명은 필수입니다.")
        @Size(max = 100, message = "쿠폰명은 100자 이내로 입력해주세요.")
        String couponName,

        @Size(max = 500, message = "쿠폰 설명은 500자 이내로 입력해주세요.")
        String couponDescription,

        @NotNull(message = "할인 유형은 필수입니다.")
        DiscountType discountType,

        @Positive(message = "할인 금액은 0보다 커야 합니다.")
        BigDecimal discountAmount,

        @Positive(message = "할인율은 0보다 커야 합니다.")
        BigDecimal discountRate,

        @Positive(message = "최대 할인 금액은 0보다 커야 합니다.")
        BigDecimal maxDiscountAmount,

        @PositiveOrZero(message = "최소 주문 금액은 0 이상이어야 합니다.")
        BigDecimal minimumOrderAmount,

        @Positive(message = "필요한 라이브 시청자 수는 0보다 커야 합니다.")
        Integer requiredLiveViewerCount,

        @NotNull(message = "쿠폰 총 수량은 필수입니다.")
        @Positive(message = "쿠폰 총 수량은 0보다 커야 합니다.")
        Integer totalQuantity,

        @NotNull(message = "1인당 발급 제한 수량은 필수입니다.")
        @Positive(message = "1인당 발급 제한 수량은 0보다 커야 합니다.")
        Integer perUserLimit,

        @NotNull(message = "쿠폰 시작일은 필수입니다.")
        LocalDateTime startAt,

        @NotNull(message = "쿠폰 종료일은 필수입니다.")
        LocalDateTime endAt

) {
}