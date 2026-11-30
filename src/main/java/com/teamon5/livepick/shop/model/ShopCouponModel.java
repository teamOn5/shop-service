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

    // 수정: DB 컬럼 자릿수(금액 DECIMAL(12, 2), 할인율 DECIMAL(5, 2))에 맞춘 검증 기준 추가
    private static final int DECIMAL_SCALE = 2;
    private static final int AMOUNT_INTEGER_DIGITS = 10;
    private static final int RATE_INTEGER_DIGITS = 3;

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

    // 수정: 라이브 시청자 수 조건이 있으면 라이브 쿠폰, 없으면 일반 쿠폰
    public boolean isLiveCoupon() {
        return requiredLiveViewerCount != null;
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

        // 수정: 최소 주문 금액이 DB에 그대로 저장될 수 있는 자릿수인지 검증
        validateDecimalDigits(validMinimumOrderAmount, AMOUNT_INTEGER_DIGITS, "최소 주문 금액");

        if (validMinimumOrderAmount.signum() < 0) {
            throw new IllegalArgumentException("최소 주문 금액은 0원 이상이어야 합니다.");
        }

        // 수정: 최대 할인 금액은 입력한 경우 저장 가능한 자릿수이고 0원보다 커야 하도록 검증 추가
        if (maxDiscountAmount != null) {
            validateDecimalDigits(maxDiscountAmount, AMOUNT_INTEGER_DIGITS, "최대 할인 금액");

            if (maxDiscountAmount.signum() <= 0) {
                throw new IllegalArgumentException("최대 할인 금액은 0원보다 커야 합니다.");
            }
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
            if (discountAmount == null) {
                throw new IllegalArgumentException("정액 할인은 할인 금액이 필수입니다.");
            }

            // 수정: 저장 시 0.00으로 바뀌지 않도록 자릿수를 먼저 검증한 뒤 양수 여부 확인
            validateDecimalDigits(discountAmount, AMOUNT_INTEGER_DIGITS, "할인 금액");

            if (discountAmount.signum() <= 0) {
                throw new IllegalArgumentException("정액 할인은 할인 금액이 0원보다 커야 합니다.");
            }

            if (discountRate != null) {
                throw new IllegalArgumentException("정액 할인에는 할인율을 입력할 수 없습니다.");
            }
        }

        if (discountType == DiscountType.PERCENT) {
            if (discountRate == null) {
                throw new IllegalArgumentException("정률 할인은 할인율이 필수입니다.");
            }

            // 수정: 저장 시 0.00으로 바뀌지 않도록 자릿수를 먼저 검증한 뒤 범위 확인
            validateDecimalDigits(discountRate, RATE_INTEGER_DIGITS, "할인율");

            if (discountRate.signum() <= 0 || discountRate.compareTo(MAX_DISCOUNT_RATE) > 0) {
                throw new IllegalArgumentException("정률 할인은 할인율이 0% 초과 100% 이하여야 합니다.");
            }

            if (discountAmount != null) {
                throw new IllegalArgumentException("정률 할인에는 할인 금액을 입력할 수 없습니다.");
            }
        }
    }

    // 수정: 소수점 둘째 자리까지만 허용하고 정수 부분 자릿수가 컬럼 범위를 넘지 않는지 검증
    private void validateDecimalDigits(BigDecimal value, int maxIntegerDigits, String fieldName) {
        BigDecimal normalizedValue = value.stripTrailingZeros();

        if (normalizedValue.scale() > DECIMAL_SCALE) {
            throw new IllegalArgumentException(fieldName + "은(는) 소수점 둘째 자리까지만 입력할 수 있습니다.");
        }

        // 수정: scale이 매우 큰 음수일 때 int 범위를 넘지 않도록 long으로 계산
        long integerDigits = (long) normalizedValue.precision() - normalizedValue.scale();

        if (integerDigits > maxIntegerDigits) {
            throw new IllegalArgumentException(fieldName + "이(가) 허용 범위를 초과했습니다.");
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
