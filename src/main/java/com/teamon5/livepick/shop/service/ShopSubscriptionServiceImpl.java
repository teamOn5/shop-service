package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopSubscriptionModel;
import com.teamon5.livepick.shop.repository.ShopSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopSubscriptionServiceImpl implements ShopSubscriptionService {

    private final ShopFinder shopFinder;
    private final ShopSubscriptionRepository shopSubscriptionRepository;

    // 쇼핑몰 구독 회원 목록 조회 (최근 구독순)
    @Override
    public Page<ShopSubscriberResponse> getSubscribers(String shopUuid, int page, int size) {
        PageRequestValidator.validate(page, size);

        ShopModel shopModel = shopFinder.getShop(shopUuid);

        List<ShopSubscriberResponse> subscribers = shopSubscriptionRepository
                .findActiveByShopId(shopModel.getShopId(), page, size)
                .stream()
                .map(ShopSubscriberResponse::from)
                .toList();
        long totalCount = shopSubscriptionRepository.countActiveByShopId(shopModel.getShopId());

        return new PageImpl<>(subscribers, PageRequest.of(page, size), totalCount);
    }

    // 쇼핑몰 구독 (해지했던 쇼핑몰이면 다시 구독)
    @Override
    @Transactional
    public ShopSubscriptionResponse subscribe(String shopUuid, String subscriberUuid) {
        // 수정: 구독 버튼을 연속으로 눌러도 중복 구독이 생기지 않고 요청 순서대로 처리되도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        Optional<ShopSubscriptionModel> existingSubscription = shopSubscriptionRepository
                .findByShopIdAndSubscriberUuid(shopModel.getShopId(), subscriberUuid);
        ShopSubscriptionModel subscriptionModel;

        if (existingSubscription.isPresent()) {
            subscriptionModel = existingSubscription.get();
            subscriptionModel.resubscribe();
        } else {
            subscriptionModel = ShopSubscriptionModel.subscribe(shopModel.getShopId(), subscriberUuid);
        }

        ShopSubscriptionModel savedSubscription = shopSubscriptionRepository.save(subscriptionModel);

        return ShopSubscriptionResponse.from(shopUuid, savedSubscription);
    }

    // 쇼핑몰 구독 해지
    @Override
    @Transactional
    public ShopSubscriptionResponse unsubscribe(String shopUuid, String subscriberUuid) {
        // 수정: 구독과 해지가 연속으로 들어와도 요청 순서대로 처리되도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        ShopSubscriptionModel subscriptionModel = shopSubscriptionRepository
                .findByShopIdAndSubscriberUuid(shopModel.getShopId(), subscriberUuid)
                .orElseThrow(() -> new IllegalStateException("구독 중인 쇼핑몰이 아닙니다."));

        subscriptionModel.unsubscribe();

        ShopSubscriptionModel savedSubscription = shopSubscriptionRepository.save(subscriptionModel);

        return ShopSubscriptionResponse.from(shopUuid, savedSubscription);
    }
}
