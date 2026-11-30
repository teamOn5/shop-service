package com.teamon5.livepick.shop.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopCouponModel {

    private static final BigDecimal MAX_DISCOUNT_RATE = new BigDecimal("100");

    private Long couponId;
    private Long shopId;
    private String couponName;
    private String couponDescription;
    private DiscountType discountType;
    private String couponUuid;
    private BigDecimal discountAmount;
    private BigDecimal discountRate;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minimumOrderAmount;
    private Integer requiredLiveViewerCount;
    private Integer totalQuantity;
    private Integer issuedQuantity;
    private Integer perUserLimit;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 쿠폰 등록
    public static ShopCouponModel create(
            Long shopId,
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
        ShopCouponModel couponModel = ShopCouponModel.builder()
                .shopId(shopId)
                .issuedQuantity(0)
                .isActive(true)
                .build();

        couponModel.applyCouponInfo(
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

        return couponModel;
    }

    // 쿠폰 수정
    public void update(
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
        if (totalQuantity != null && totalQuantity < issuedQuantity) {
            throw new IllegalArgumentException("총 발급 수량은 이미 발급된 수량보다 적을 수 없습니다.");
        }

        applyCouponInfo(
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
    }

    // 쿠폰 비활성화
    public void deactivate() {
        this.isActive = false;
    }

    // 현재 발급 가능한 쿠폰인지 확인 (활성 상태, 발급 기간, 남은 수량)
    public boolean isIssuable(LocalDateTime now) {
        if (!Boolean.TRUE.equals(isActive)) {
            return false;
        }

        if (now.isBefore(startAt) || now.isAfter(endAt)) {
            return false;
        }

        return totalQuantity == null || issuedQuantity < totalQuantity;
    }

    // 쿠폰 발급 수량 증가
    public void increaseIssuedQuantity(LocalDateTime now) {
        if (!isIssuable(now)) {
            throw new IllegalStateException("발급할 수 없는 쿠폰입니다.");
        }

        this.issuedQuantity = issuedQuantity + 1;
    }

    private void applyCouponInfo(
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
        if (couponName == null || couponName.isBlank()) {
            throw new IllegalArgumentException("쿠폰 이름은 필수입니다.");
        }

        validateDiscount(discountType, discountAmount, discountRate);
        validatePeriod(startAt, endAt);

        BigDecimal validMinimumOrderAmount = minimumOrderAmount == null ? BigDecimal.ZERO : minimumOrderAmount;

        if (validMinimumOrderAmount.signum() < 0) {
            throw new IllegalArgumentException("최소 주문 금액은 0원 이상이어야 합니다.");
        }

        // 수정: 최대 할인 금액은 입력한 경우 0원보다 커야 하도록 검증 추가
        if (maxDiscountAmount != null && maxDiscountAmount.signum() <= 0) {
            throw new IllegalArgumentException("최대 할인 금액은 0원보다 커야 합니다.");
        }

        // 수정: 라이브 시청자 수 조건은 입력한 경우 1명 이상이어야 하도록 검증 추가
        if (requiredLiveViewerCount != null && requiredLiveViewerCount < 1) {
            throw new IllegalArgumentException("라이브 시청자 수 조건은 1명 이상이어야 합니다.");
        }

        if (totalQuantity != null && totalQuantity < 1) {
            throw new IllegalArgumentException("총 발급 수량은 1개 이상이어야 합니다.");
        }

        int validPerUserLimit = perUserLimit == null ? 1 : perUserLimit;

        if (validPerUserLimit < 1) {
            throw new IllegalArgumentException("사용자별 발급 제한 수량은 1개 이상이어야 합니다.");
        }

        this.couponName = couponName;
        this.couponDescription = couponDescription;
        this.discountType = discountType;
        this.discountAmount = discountAmount;
        this.discountRate = discountRate;
        this.maxDiscountAmount = maxDiscountAmount;
        this.minimumOrderAmount = validMinimumOrderAmount;
        this.requiredLiveViewerCount = requiredLiveViewerCount;
        this.totalQuantity = totalQuantity;
        this.perUserLimit = validPerUserLimit;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    private void validateDiscount(DiscountType discountType, BigDecimal discountAmount, BigDecimal discountRate) {
        if (discountType == null) {
            throw new IllegalArgumentException("할인 방식은 필수입니다.");
        }

        if (discountType == DiscountType.FIXED) {
            if (discountAmount == null || discountAmount.signum() <= 0) {
                throw new IllegalArgumentException("정액 할인은 할인 금액이 0원보다 커야 합니다.");
            }

            if (discountRate != null) {
                throw new IllegalArgumentException("정액 할인에는 할인율을 입력할 수 없습니다.");
            }
        }

        if (discountType == DiscountType.PERCENT) {
            if (discountRate == null || discountRate.signum() <= 0 || discountRate.compareTo(MAX_DISCOUNT_RATE) > 0) {
                throw new IllegalArgumentException("정률 할인은 할인율이 0% 초과 100% 이하여야 합니다.");
            }

            if (discountAmount != null) {
                throw new IllegalArgumentException("정률 할인에는 할인 금액을 입력할 수 없습니다.");
            }
        }
    }

    private void validatePeriod(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null || endAt == null) {
            throw new IllegalArgumentException("쿠폰 발급 시작 일시와 종료 일시는 필수입니다.");
        }

        if (!startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("쿠폰 발급 시작 일시는 종료 일시보다 앞서야 합니다.");
        }
    }
}
