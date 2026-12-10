package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ShopSubscriptionRepository {

    Optional<ShopSubscriptionModel> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid);

    List<ShopSubscriptionModel> findActiveByShopId(Long shopId, int page, int size);

    long countActiveByShopId(Long shopId);

    // 추가: 같은 회원의 구독 요청이 순서대로 처리되도록 회원의 구독 행을 모두 잠금 (구독 100개 제한용)
    void lockBySubscriberUuid(String subscriberUuid);

    // 추가: 회원이 구독 중인 쇼핑몰 수 조회
    long countActiveBySubscriberUuid(String subscriberUuid);

    // 추가: 회원이 구독 중인 구독 목록 (최근 구독순)
    List<ShopSubscriptionModel> findActiveBySubscriberUuid(String subscriberUuid);

    // 추가: 여러 쇼핑몰의 구독자 수 (구독자가 없는 쇼핑몰은 결과에 없음)
    Map<Long, Long> countActiveByShopIds(Collection<Long> shopIds);

    ShopSubscriptionModel save(ShopSubscriptionModel subscriptionModel);
}
