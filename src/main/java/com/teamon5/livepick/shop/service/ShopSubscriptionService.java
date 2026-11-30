package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import org.springframework.data.domain.Page;

public interface ShopSubscriptionService {

    Page<ShopSubscriberResponse> getSubscribers(String shopUuid, int page, int size);

    ShopSubscriptionResponse subscribe(String shopUuid, String subscriberUuid);

    ShopSubscriptionResponse unsubscribe(String shopUuid, String subscriberUuid);
}
