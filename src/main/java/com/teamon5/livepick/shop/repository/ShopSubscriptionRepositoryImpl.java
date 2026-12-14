package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopSubscription;
import com.teamon5.livepick.shop.model.ShopSubscriptionModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopSubscriptionRepositoryImpl implements ShopSubscriptionRepository {

    private final ShopSubscriptionJpaRepository shopSubscriptionJpaRepository;

    // 쇼핑몰과 구독자로 구독 정보 조회 (구독 해지 이력 포함)
    @Override
    public Optional<ShopSubscriptionModel> findByShopIdAndSubscriberUuid(Long shopId, String subscriberUuid) {
        return shopSubscriptionJpaRepository.findByShopIdAndSubscriberUuid(shopId, subscriberUuid)
                .map(ShopSubscription::toModel);
    }

    // 쇼핑몰의 구독 중인 회원 목록 조회 (최근 구독순)
    @Override
    public List<ShopSubscriptionModel> findActiveByShopId(Long shopId, int page, int size) {
        // 구독일이 같을 때도 페이지 간 순서가 바뀌지 않도록 구독 ID를 보조 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("subscribedAt"),
                Sort.Order.desc("subscriptionId")
        );
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return shopSubscriptionJpaRepository.findAllByShopIdAndIsActiveTrue(shopId, pageRequest)
                .stream()
                .map(ShopSubscription::toModel)
                .toList();
    }

    // 쇼핑몰의 구독 중인 회원 수 조회
    @Override
    public long countActiveByShopId(Long shopId) {
        return shopSubscriptionJpaRepository.countByShopIdAndIsActiveTrue(shopId);
    }

    // 추가: 회원의 구독 행을 모두 잠금 (다른 구독 요청이 끝날 때까지 대기)
    @Override
    public void lockBySubscriberUuid(String subscriberUuid) {
        shopSubscriptionJpaRepository.findAllBySubscriberUuidForUpdate(subscriberUuid);
    }

    // 추가: 회원이 구독 중인 쇼핑몰 수 조회
    @Override
    public long countActiveBySubscriberUuid(String subscriberUuid) {
        return shopSubscriptionJpaRepository.countBySubscriberUuidAndIsActiveTrue(subscriberUuid);
    }

    // 추가: 회원이 구독 중인 구독 목록 (최근 구독순, 구독일이 같으면 구독 ID 역순)
    @Override
    public List<ShopSubscriptionModel> findActiveBySubscriberUuid(String subscriberUuid) {
        Sort sort = Sort.by(
                Sort.Order.desc("subscribedAt"),
                Sort.Order.desc("subscriptionId")
        );

        return shopSubscriptionJpaRepository.findAllBySubscriberUuidAndIsActiveTrue(subscriberUuid, sort)
                .stream()
                .map(ShopSubscription::toModel)
                .toList();
    }

    // 추가: 여러 쇼핑몰의 구독자 수를 쿼리 한 번으로 조회
    @Override
    public Map<Long, Long> countActiveByShopIds(Collection<Long> shopIds) {
        if (shopIds.isEmpty()) {
            return Map.of();
        }

        Map<Long, Long> counts = new HashMap<>();

        for (Object[] row : shopSubscriptionJpaRepository.countActiveGroupByShopId(shopIds)) {
            counts.put((Long) row[0], (Long) row[1]);
        }

        return counts;
    }

    // 구독 정보 저장
    @Override
    public ShopSubscriptionModel save(ShopSubscriptionModel subscriptionModel) {
        ShopSubscription savedSubscription = shopSubscriptionJpaRepository.save(ShopSubscription.from(subscriptionModel));

        return savedSubscription.toModel();
    }
}