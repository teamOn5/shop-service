package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;

import java.util.List;
import java.util.Optional;

public interface ShopSubscriptionRepository {

    Optional<ShopSubscriptionModel> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid);

    List<ShopSubscriptionModel> findActiveByShopId(Long shopId, int page, int size);

    long countActiveByShopId(Long shopId);

    // 추가: 같은 회원의 구독 요청이 순서대로 처리되도록 회원의 구독 행을 모두 잠금 (구독 100개 제한용)
    void lockBySubscriberUuid(String subscriberUuid);

    // 추가: 회원이 구독 중인 쇼핑몰 수 조회
    long countActiveBySubscriberUuid(String subscriberUuid);

    ShopSubscriptionModel save(ShopSubscriptionModel subscriptionModel);
}
