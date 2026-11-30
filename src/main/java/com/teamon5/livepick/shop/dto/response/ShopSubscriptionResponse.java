package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;

import java.time.LocalDateTime;

public record ShopSubscriptionResponse(
        String shopUuid,
        Boolean isActive,
        LocalDateTime subscribedAt,
        LocalDateTime unsubscribedAt
) {

    public static ShopSubscriptionResponse from(String shopUuid, ShopSubscriptionModel subscriptionModel) {
        return new ShopSubscriptionResponse(
                shopUuid,
                subscriptionModel.getIsActive(),
                subscriptionModel.getSubscribedAt(),
                subscriptionModel.getUnsubscribedAt()
        );
    }
}
