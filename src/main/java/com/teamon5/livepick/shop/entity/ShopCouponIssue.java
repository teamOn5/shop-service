package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.CouponIssueStatus;
import com.teamon5.livepick.shop.model.ShopCouponIssueModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "shop_coupon_issue")
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopCouponIssue {

    // 수정: 쿠폰 발급 시 DB가 ID를 자동 증가로 생성하도록 변경
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_issue_id", nullable = false)
    private Long couponIssueId;

    @Column(name = "coupon_id", nullable = false)
    private Long couponId;

    @Column(name = "user_uuid", nullable = false, length = 36)
    private String userUuid;

    // 수정: 문자열 대신 CouponIssueStatus enum을 사용하고 DB에는 이름(ISSUED 등)으로 저장
    @Enumerated(EnumType.STRING)
    @Column(name = "issue_status", nullable = false, length = 30)
    private CouponIssueStatus issueStatus;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    // 수정: Model에서 Entity로 변환할 때 사용할 Builder 생성자 추가
    @Builder
    private ShopCouponIssue(
            Long couponIssueId,
            Long couponId,
            String userUuid,
            CouponIssueStatus issueStatus,
            LocalDateTime issuedAt,
            LocalDateTime usedAt,
            LocalDateTime expiredAt
    ) {
        this.couponIssueId = couponIssueId;
        this.couponId = couponId;
        this.userUuid = userUuid;
        this.issueStatus = issueStatus;
        this.issuedAt = issuedAt;
        this.usedAt = usedAt;
        this.expiredAt = expiredAt;
    }

    // 수정: Model을 Entity로 변환하는 메서드 추가
    public static ShopCouponIssue from(ShopCouponIssueModel couponIssueModel) {
        return ShopCouponIssue.builder()
                .couponIssueId(couponIssueModel.getCouponIssueId())
                .couponId(couponIssueModel.getCouponId())
                .userUuid(couponIssueModel.getUserUuid())
                .issueStatus(couponIssueModel.getIssueStatus())
                .issuedAt(couponIssueModel.getIssuedAt())
                .usedAt(couponIssueModel.getUsedAt())
                .expiredAt(couponIssueModel.getExpiredAt())
                .build();
    }

    // 수정: Entity를 Model로 변환하는 메서드 추가
    public ShopCouponIssueModel toModel() {
        return ShopCouponIssueModel.builder()
                .couponIssueId(couponIssueId)
                .couponId(couponId)
                .userUuid(userUuid)
                .issueStatus(issueStatus)
                .issuedAt(issuedAt)
                .usedAt(usedAt)
                .expiredAt(expiredAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        // 수정: 발급 상태 기본값을 enum으로 변경
        if (issueStatus == null) {
            issueStatus = CouponIssueStatus.ISSUED;
        }

        if (issuedAt == null) {
            issuedAt = LocalDateTime.now();
        }
    }
}
