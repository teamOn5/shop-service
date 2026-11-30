package com.teamon5.livepick.shop.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopSubscriptionModel {

    private Long subscriptionId;
    private Long shopId;
    private String subscriberUuid;
    private LocalDateTime subscribedAt;
    private LocalDateTime unsubscribedAt;
    private Boolean isActive;

    // 쇼핑몰 구독
    public static ShopSubscriptionModel subscribe(Long shopId, String subscriberUuid) {
        return ShopSubscriptionModel.builder()
                .shopId(shopId)
                .subscriberUuid(subscriberUuid)
                .subscribedAt(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    // 구독 해지한 쇼핑몰 다시 구독
    public void resubscribe() {
        if (Boolean.TRUE.equals(isActive)) {
            throw new IllegalStateException("이미 구독 중인 쇼핑몰입니다.");
        }

        this.isActive = true;
        this.subscribedAt = LocalDateTime.now();
        this.unsubscribedAt = null;
    }

    // 쇼핑몰 구독 해지
    public void unsubscribe() {
        if (!Boolean.TRUE.equals(isActive)) {
            throw new IllegalStateException("구독 중인 쇼핑몰이 아닙니다.");
        }

        this.isActive = false;
        this.unsubscribedAt = LocalDateTime.now();
    }
}
