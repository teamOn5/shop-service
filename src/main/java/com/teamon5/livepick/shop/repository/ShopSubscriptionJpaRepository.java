package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopSubscription;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShopSubscriptionJpaRepository extends JpaRepository<ShopSubscription, Long> {

    Optional<ShopSubscription> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid);

    List<ShopSubscription> findAllByShopIdAndIsActiveTrue(Long shopId, Pageable pageable);

    long countByShopIdAndIsActiveTrue(Long shopId);

    // 추가: 같은 회원의 구독 요청이 동시에 들어와도 순서대로 처리되도록 회원의 구독 행을 모두 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShopSubscription s where s.subscriberUuid = :subscriberUuid")
    List<ShopSubscription> findAllBySubscriberUuidForUpdate(@Param("subscriberUuid") String subscriberUuid);

    // 추가: 회원이 구독 중인 쇼핑몰 수
    long countBySubscriberUuidAndIsActiveTrue(String subscriberUuid);
}
