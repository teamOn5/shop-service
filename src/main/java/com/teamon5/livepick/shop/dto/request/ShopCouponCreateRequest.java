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

        @NotBlank(message = "쿠폰 이름은 필수입니다.")
        @Size(max = 100, message = "쿠폰 이름은 100자 이하로 입력해 주세요.")
        String couponName,

        @Size(max = 500, message = "쿠폰 설명은 500자 이하로 입력해 주세요.")
        String couponDescription,

        @NotNull(message = "할인 방식은 필수입니다.")
        DiscountType discountType,

        @PositiveOrZero(message = "할인 금액은 0원 이상이어야 합니다.")
        BigDecimal discountAmount,

        @PositiveOrZero(message = "할인율은 0% 이상이어야 합니다.")
        BigDecimal discountRate,

        @PositiveOrZero(message = "최대 할인 금액은 0원 이상이어야 합니다.")
        BigDecimal maxDiscountAmount,

        @PositiveOrZero(message = "최소 주문 금액은 0원 이상이어야 합니다.")
        BigDecimal minimumOrderAmount,

        @PositiveOrZero(message = "라이브 시청자 수 조건은 0명 이상이어야 합니다.")
        Integer requiredLiveViewerCount,

        @Positive(message = "총 발급 수량은 1개 이상이어야 합니다.")
        Integer totalQuantity,

        @Positive(message = "사용자별 발급 제한 수량은 1개 이상이어야 합니다.")
        Integer perUserLimit,

        @NotNull(message = "쿠폰 발급 시작 일시는 필수입니다.")
        LocalDateTime startAt,

        @NotNull(message = "쿠폰 발급 종료 일시는 필수입니다.")
        LocalDateTime endAt

) {
}