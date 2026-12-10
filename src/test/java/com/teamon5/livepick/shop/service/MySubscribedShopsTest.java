package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// USER-SHOP-04 내 구독 쇼핑몰 목록 (MySQL: 테스트용 H2)
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@ActiveProfiles("test")
class MySubscribedShopsTest {

    @Autowired
    private ShopSubscriptionService shopSubscriptionService;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopRepository shopRepository;

    @Test
    void 구독_중인_영업_휴업_쇼핑몰만_최근_구독순으로_구독자_수와_함께_조회한다() {
        String me = UUID.randomUUID().toString();
        String other = UUID.randomUUID().toString();

        ShopModel first = activeShop();
        ShopModel second = activeShop();
        ShopModel unsubscribed = activeShop();
        ShopModel suspended = activeShop();

        shopSubscriptionService.subscribe(first.getShopUuid(), me);
        shopSubscriptionService.subscribe(second.getShopUuid(), me);
        shopSubscriptionService.subscribe(second.getShopUuid(), other);
        shopSubscriptionService.subscribe(unsubscribed.getShopUuid(), me);
        shopSubscriptionService.unsubscribe(unsubscribed.getShopUuid(), me);
        shopSubscriptionService.subscribe(suspended.getShopUuid(), me);
        shopService.changeStatusByAdmin(suspended.getShopUuid(), ShopStatus.SUSPENDED);

        List<MySubscribedShopResponse> result = shopSubscriptionService.getMySubscribedShops(me);

        assertThat(result).extracting(MySubscribedShopResponse::shopUuid)
                .containsExactlyInAnyOrder(first.getShopUuid(), second.getShopUuid());
        assertThat(result.get(0).subscribedAt()).isAfterOrEqualTo(result.get(1).subscribedAt());

        MySubscribedShopResponse secondResponse = result.stream()
                .filter(response -> response.shopUuid().equals(second.getShopUuid()))
                .findFirst().orElseThrow();
        assertThat(secondResponse.subscriberCount()).isEqualTo(2L);
        assertThat(secondResponse.shopName()).isEqualTo(second.getShopName());
        assertThat(secondResponse.shopStatus()).isEqualTo(ShopStatus.ACTIVE);
        assertThat(secondResponse.logoUrl()).isNull();
    }

    @Test
    void 구독이_없으면_빈_목록을_반환한다() {
        assertThat(shopSubscriptionService.getMySubscribedShops(UUID.randomUUID().toString())).isEmpty();
    }

    private ShopModel activeShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, "소개", "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        return shop;
    }
}
