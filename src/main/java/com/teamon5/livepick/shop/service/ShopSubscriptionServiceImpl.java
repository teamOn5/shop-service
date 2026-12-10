package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import com.teamon5.livepick.shop.event.ShopEventFactory;
import com.teamon5.livepick.shop.event.ShopEventPublisher;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopSubscriptionModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.repository.ShopSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopSubscriptionServiceImpl implements ShopSubscriptionService {

    // 추가: 회원 한 명이 구독할 수 있는 최대 쇼핑몰 수
    static final int MAX_SUBSCRIPTIONS_PER_USER = 100;

    private final ShopFinder shopFinder;
    private final ShopSubscriptionRepository shopSubscriptionRepository;
    private final ShopEventPublisher shopEventPublisher;
    private final ShopEventFactory shopEventFactory;
    private final ShopRepository shopRepository;
    private final ShopMediaService shopMediaService;

    // 추가: 내 구독 쇼핑몰 목록 (최근 구독순)
    // - 구독 원본(MySQL)과 쇼핑몰 원본(MySQL)을 바로 읽음 → 구독·취소 직후에도 목록이 바로 맞음
    // - 회원당 구독은 최대 100개라 페이지 없이 한 번에 반환하고, 쿼리는 구독·쇼핑몰·구독자 수 3번으로 고정
    // - 사용자 노출 정책과 같게 영업·휴업 쇼핑몰만 보여줌 (승인 대기·정지·삭제 쇼핑몰은 제외)
    @Override
    public List<MySubscribedShopResponse> getMySubscribedShops(String userUuid) {
        List<ShopSubscriptionModel> subscriptions = shopSubscriptionRepository.findActiveBySubscriberUuid(userUuid);

        if (subscriptions.isEmpty()) {
            return List.of();
        }

        List<Long> shopIds = subscriptions.stream()
                .map(ShopSubscriptionModel::getShopId)
                .toList();

        Map<Long, ShopModel> shopsById = shopRepository.findAllByShopIds(shopIds).stream()
                .collect(Collectors.toMap(ShopModel::getShopId, Function.identity()));
        Map<Long, Long> subscriberCounts = shopSubscriptionRepository.countActiveByShopIds(shopIds);

        return subscriptions.stream()
                .filter(subscription -> {
                    ShopModel shopModel = shopsById.get(subscription.getShopId());
                    return shopModel != null && shopModel.isVisibleToUser();
                })
                .map(subscription -> {
                    ShopModel shopModel = shopsById.get(subscription.getShopId());

                    return MySubscribedShopResponse.of(
                            shopModel,
                            shopMediaService.getViewUrl(shopModel.getLogoMediaId()),
                            subscriberCounts.getOrDefault(shopModel.getShopId(), 0L),
                            subscription.getSubscribedAt()
                    );
                })
                .toList();
    }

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

    // 수정: 현재 사용자의 해당 쇼핑몰 구독 여부 조회 (구독한 적이 없으면 구독하지 않은 상태로 응답)
    @Override
    public ShopSubscriptionResponse getMySubscription(String shopUuid, String userUuid) {
        // 수정: 승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 처리
        ShopModel shopModel = shopFinder.getVisibleShop(shopUuid);

        return shopSubscriptionRepository.findByShopIdAndSubscriberUuid(shopModel.getShopId(), userUuid)
                .map(subscriptionModel -> ShopSubscriptionResponse.from(shopUuid, subscriptionModel))
                .orElseGet(() -> ShopSubscriptionResponse.notSubscribed(shopUuid));
    }

    // 쇼핑몰 구독 (해지했던 쇼핑몰이면 다시 구독)
    @Override
    @Transactional
    public ShopSubscriptionResponse subscribe(String shopUuid, String userUuid) {
        // 수정: 구독 버튼을 연속으로 눌러도 중복 구독이 생기지 않고 요청 순서대로 처리되도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        // 추가: 승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 처리
        if (!shopModel.isVisibleToUser()) {
            throw new BusinessException(ShopErrorCode.SHOP_NOT_FOUND);
        }

        // 추가: 여러 기기에서 서로 다른 쇼핑몰을 동시에 구독해도 100개를 넘지 않도록 회원의 구독 행을 먼저 잠금
        // (잠금을 얻은 뒤에 조회해야 앞선 요청이 추가한 구독까지 최신 값으로 셀 수 있음)
        shopSubscriptionRepository.lockBySubscriberUuid(userUuid);

        Optional<ShopSubscriptionModel> existingSubscription = shopSubscriptionRepository
                .findByShopIdAndSubscriberUuid(shopModel.getShopId(), userUuid);
        ShopSubscriptionModel subscriptionModel;

        // 수정: PUT 요청이므로 이미 구독 중이면 에러 없이 현재 구독 상태를 그대로 응답
        if (existingSubscription.isPresent() && Boolean.TRUE.equals(existingSubscription.get().getIsActive())) {
            return ShopSubscriptionResponse.from(shopUuid, existingSubscription.get());
        }

        // 추가: 휴업 중인 쇼핑몰은 화면에는 보이지만 새로 구독할 수는 없음
        if (!shopModel.isSubscribable()) {
            throw new BusinessException(ShopErrorCode.SHOP_NOT_SUBSCRIBABLE);
        }

        // 추가: 회원 한 명당 구독은 최대 100개
        long activeSubscriptionCount = shopSubscriptionRepository.countActiveBySubscriberUuid(userUuid);

        if (activeSubscriptionCount >= MAX_SUBSCRIPTIONS_PER_USER) {
            throw new BusinessException(ShopErrorCode.SUBSCRIPTION_LIMIT_EXCEEDED);
        }

        if (existingSubscription.isPresent()) {
            subscriptionModel = existingSubscription.get();
            subscriptionModel.resubscribe();
        } else {
            subscriptionModel = ShopSubscriptionModel.subscribe(shopModel.getShopId(), userUuid);
        }

        ShopSubscriptionModel savedSubscription = shopSubscriptionRepository.save(subscriptionModel);

        // 실제로 구독 상태가 바뀐 경우에만 발행 (이미 구독 중이면 위에서 그대로 응답)
        shopEventPublisher.publish(shopEventFactory.subscribed(shopUuid, userUuid, savedSubscription.getSubscribedAt()));

        return ShopSubscriptionResponse.from(shopUuid, savedSubscription);
    }

    // 쇼핑몰 구독 해지 (휴업·승인 대기·정지 상태여도 해지는 가능)
    @Override
    @Transactional
    public ShopSubscriptionResponse unsubscribe(String shopUuid, String userUuid) {
        // 수정: 구독과 해지가 연속으로 들어와도 요청 순서대로 처리되도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        Optional<ShopSubscriptionModel> existingSubscription = shopSubscriptionRepository
                .findByShopIdAndSubscriberUuid(shopModel.getShopId(), userUuid);

        // 수정: DELETE 요청이므로 구독 중이 아니면 에러 없이 현재 상태를 그대로 응답
        if (existingSubscription.isEmpty()) {
            return ShopSubscriptionResponse.notSubscribed(shopUuid);
        }

        ShopSubscriptionModel subscriptionModel = existingSubscription.get();

        if (!Boolean.TRUE.equals(subscriptionModel.getIsActive())) {
            return ShopSubscriptionResponse.from(shopUuid, subscriptionModel);
        }

        subscriptionModel.unsubscribe();

        ShopSubscriptionModel savedSubscription = shopSubscriptionRepository.save(subscriptionModel);

        // 실제로 구독이 해지된 경우에만 발행 (구독 중이 아니면 위에서 그대로 응답)
        shopEventPublisher.publish(shopEventFactory.unsubscribed(shopUuid, userUuid, savedSubscription.getUnsubscribedAt()));

        return ShopSubscriptionResponse.from(shopUuid, savedSubscription);
    }
}