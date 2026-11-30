package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;

import java.time.LocalDateTime;

public record ShopSubscriberResponse(
        String subscriberUuid,
        LocalDateTime subscribedAt
) {

    public static ShopSubscriberResponse from(ShopSubscriptionModel subscriptionModel) {
        return new ShopSubscriberResponse(
                subscriptionModel.getSubscriberUuid(),
                subscriptionModel.getSubscribedAt()
        );
    }
}
