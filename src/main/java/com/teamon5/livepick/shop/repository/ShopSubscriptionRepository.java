package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;

import java.util.List;
import java.util.Optional;

public interface ShopSubscriptionRepository {

    Optional<ShopSubscriptionModel> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid);

    List<ShopSubscriptionModel> findActiveByShopId(Long shopId, int page, int size);

    long countActiveByShopId(Long shopId);

    ShopSubscriptionModel save(ShopSubscriptionModel subscriptionModel);
}
