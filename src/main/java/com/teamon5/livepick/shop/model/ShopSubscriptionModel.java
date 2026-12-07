package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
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
            throw new BusinessException(ShopErrorCode.ALREADY_SUBSCRIBED);
        }

        this.isActive = true;
        this.subscribedAt = LocalDateTime.now();
        this.unsubscribedAt = null;
    }

    // 쇼핑몰 구독 해지
    public void unsubscribe() {
        if (!Boolean.TRUE.equals(isActive)) {
            throw new BusinessException(ShopErrorCode.NOT_SUBSCRIBED);
        }

        this.isActive = false;
        this.unsubscribedAt = LocalDateTime.now();
    }
}
