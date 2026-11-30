package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.DiscountType;
import com.teamon5.livepick.shop.model.ShopCouponModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_coupon")
// 수정: 등록일과 수정일을 JPA Auditing으로 자동 입력
@EntityListeners(AuditingEntityListener.class)
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopCoupon {

    // 수정: 쿠폰 등록 시 DB가 ID를 자동 증가로 생성하도록 변경
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_id", nullable = false)
    private Long couponId;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "coupon_name", nullable = false, length = 100)
    private String couponName;

    // 수정: DB 명세에 맞춰 쿠폰 설명 길이를 500으로 지정
    @Column(name = "coupon_description", length = 500)
    private String couponDescription;

    // 수정: 문자열 대신 DiscountType enum을 사용하고 DB에는 이름(FIXED, PERCENT)으로 저장
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private DiscountType discountType;

    @Column(name = "coupon_uuid", nullable = false, length = 36)
    private String couponUuid;

    @Column(name = "discount_amount", precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "discount_rate", precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(name = "max_discount_amount", precision = 12, scale = 2)
    private BigDecimal maxDiscountAmount;

    // 수정: 기본값은 @PrePersist에서 설정하므로 필드 초기값 제거
    @Column(name = "minimum_order_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minimumOrderAmount;

    @Column(name = "required_live_viewer_count")
    private Integer requiredLiveViewerCount;

    @Column(name = "total_quantity")
    private Integer totalQuantity;

    @Column(name = "issued_quantity", nullable = false)
    private Integer issuedQuantity;

    @Column(name = "per_user_limit", nullable = false)
    private Integer perUserLimit;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    // 수정: 등록 시 등록일 자동 입력
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정: 등록 및 수정 시 수정일 자동 입력
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 수정: Model에서 Entity로 변환할 때 사용할 Builder 생성자 추가
    @Builder
    private ShopCoupon(
            Long couponId,
            Long shopId,
            String couponName,
            String couponDescription,
            DiscountType discountType,
            String couponUuid,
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
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.couponId = couponId;
        this.shopId = shopId;
        this.couponName = couponName;
        this.couponDescription = couponDescription;
        this.discountType = discountType;
        this.couponUuid = couponUuid;
        this.discountAmount = discountAmount;
        this.discountRate = discountRate;
        this.maxDiscountAmount = maxDiscountAmount;
        this.minimumOrderAmount = minimumOrderAmount;
        this.requiredLiveViewerCount = requiredLiveViewerCount;
        this.totalQuantity = totalQuantity;
        this.issuedQuantity = issuedQuantity;
        this.perUserLimit = perUserLimit;
        this.startAt = startAt;
        this.endAt = endAt;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // 수정: Model을 Entity로 변환하는 메서드 추가
    public static ShopCoupon from(ShopCouponModel couponModel) {
        return ShopCoupon.builder()
                .couponId(couponModel.getCouponId())
                .shopId(couponModel.getShopId())
                .couponName(couponModel.getCouponName())
                .couponDescription(couponModel.getCouponDescription())
                .discountType(couponModel.getDiscountType())
                .couponUuid(couponModel.getCouponUuid())
                .discountAmount(couponModel.getDiscountAmount())
                .discountRate(couponModel.getDiscountRate())
                .maxDiscountAmount(couponModel.getMaxDiscountAmount())
                .minimumOrderAmount(couponModel.getMinimumOrderAmount())
                .requiredLiveViewerCount(couponModel.getRequiredLiveViewerCount())
                .totalQuantity(couponModel.getTotalQuantity())
                .issuedQuantity(couponModel.getIssuedQuantity())
                .perUserLimit(couponModel.getPerUserLimit())
                .startAt(couponModel.getStartAt())
                .endAt(couponModel.getEndAt())
                .isActive(couponModel.getIsActive())
                .createdAt(couponModel.getCreatedAt())
                .updatedAt(couponModel.getUpdatedAt())
                .build();
    }

    // 수정: Entity를 Model로 변환하는 메서드 추가
    public ShopCouponModel toModel() {
        return ShopCouponModel.builder()
                .couponId(couponId)
                .shopId(shopId)
                .couponName(couponName)
                .couponDescription(couponDescription)
                .discountType(discountType)
                .couponUuid(couponUuid)
                .discountAmount(discountAmount)
                .discountRate(discountRate)
                .maxDiscountAmount(maxDiscountAmount)
                .minimumOrderAmount(minimumOrderAmount)
                .requiredLiveViewerCount(requiredLiveViewerCount)
                .totalQuantity(totalQuantity)
                .issuedQuantity(issuedQuantity)
                .perUserLimit(perUserLimit)
                .startAt(startAt)
                .endAt(endAt)
                .isActive(isActive)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (couponUuid == null) {
            couponUuid = UUID.randomUUID().toString();
        }

        if (minimumOrderAmount == null) {
            minimumOrderAmount = BigDecimal.ZERO;
        }

        if (issuedQuantity == null) {
            issuedQuantity = 0;
        }

        if (perUserLimit == null) {
            perUserLimit = 1;
        }

        if (isActive == null) {
            isActive = true;
        }

        // 수정: 등록일, 수정일은 JPA Auditing이 입력하므로 직접 설정하는 코드와 @PreUpdate 제거
    }
}
