package com.teamon5.livepick.shop.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopCouponIssueModel {

    private Long couponIssueId;
    private Long couponId;
    private String userUuid;
    private CouponIssueStatus issueStatus;
    private LocalDateTime issuedAt;
    private LocalDateTime usedAt;
    private LocalDateTime expiredAt;

    // 쿠폰 발급
    public static ShopCouponIssueModel issue(Long couponId, String userUuid) {
        return ShopCouponIssueModel.builder()
                .couponId(couponId)
                .userUuid(userUuid)
                .issueStatus(CouponIssueStatus.ISSUED)
                .issuedAt(LocalDateTime.now())
                .build();
    }

    // 쿠폰 사용
    public void use() {
        validateIssued();

        this.issueStatus = CouponIssueStatus.USED;
        this.usedAt = LocalDateTime.now();
    }

    // 쿠폰 만료
    public void expire() {
        validateIssued();

        this.issueStatus = CouponIssueStatus.EXPIRED;
        this.expiredAt = LocalDateTime.now();
    }

    private void validateIssued() {
        if (issueStatus != CouponIssueStatus.ISSUED) {
            throw new IllegalStateException("사용 가능한 상태의 쿠폰이 아닙니다.");
        }
    }
}
