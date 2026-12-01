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

    // 수정: 한 번도 구독한 적이 없는 사용자의 구독 상태 응답 추가
    public static ShopSubscriptionResponse notSubscribed(String shopUuid) {
        return new ShopSubscriptionResponse(shopUuid, false, null, null);
    }
}
