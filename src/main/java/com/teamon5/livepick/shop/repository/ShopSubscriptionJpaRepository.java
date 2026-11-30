package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopSubscription;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopSubscriptionJpaRepository extends JpaRepository<ShopSubscription, Long> {

    Optional<ShopSubscription> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid);

    List<ShopSubscription> findAllByShopIdAndIsActiveTrue(Long shopId, Pageable pageable);

    long countByShopIdAndIsActiveTrue(Long shopId);
}
