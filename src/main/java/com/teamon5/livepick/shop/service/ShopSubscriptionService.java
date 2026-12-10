package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ShopSubscriptionService {

    Page<ShopSubscriberResponse> getSubscribers(String shopUuid, int page, int size);

    // 수정: 현재 사용자의 해당 쇼핑몰 구독 여부 조회 추가
    // 수정: 요청한 사용자 UUID라는 뜻이 드러나도록 매개변수 이름을 Controller와 같은 userUuid로 통일
    ShopSubscriptionResponse getMySubscription(String shopUuid, String userUuid);

    ShopSubscriptionResponse subscribe(String shopUuid, String userUuid);

    // 추가: 내 구독 쇼핑몰 목록 (최근 구독순, 최대 100개)
    List<MySubscribedShopResponse> getMySubscribedShops(String userUuid);

    ShopSubscriptionResponse unsubscribe(String shopUuid, String userUuid);
}