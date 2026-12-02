package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import org.springframework.data.domain.Page;

public interface ShopSubscriptionService {

    Page<ShopSubscriberResponse> getSubscribers(String shopUuid, int page, int size);

    // 수정: 현재 사용자의 해당 쇼핑몰 구독 여부 조회 추가
    ShopSubscriptionResponse getMySubscription(String shopUuid, String subscriberUuid);

    ShopSubscriptionResponse subscribe(String shopUuid, String subscriberUuid);

    ShopSubscriptionResponse unsubscribe(String shopUuid, String subscriberUuid);
}
