package com.teamon5.livepick.shop.event;

import com.msa.common.event.AggregateType;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.shop.ShopCreatedEvent;
import com.msa.common.event.shop.ShopEventType;
import com.msa.common.event.shop.ShopStatusChangedEvent;
import com.msa.common.event.shop.ShopSubscribedEvent;
import com.msa.common.event.shop.ShopUnsubscribedEvent;
import com.msa.common.event.shop.ShopUpdatedEvent;
import com.teamon5.livepick.shop.entity.ShopOutbox;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopOutboxJpaRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopInvitationService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Shop이 실제 업무 흐름에서 Outbox에 저장하는 메시지를,
// 다른 서비스가 쓰는 방식(common-event EventJson.fromJson(json, 이벤트 클래스))으로 다시 읽어 계약이 맞는지 확인
// (Kafka에는 이 payload 문자열이 그대로 value로, aggregate_uuid가 key로 나감)
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@ActiveProfiles("test")
class ShopEventContractTest {

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopSubscriptionService shopSubscriptionService;

    @Autowired
    private ShopInvitationService shopInvitationService;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopAdminRepository shopAdminRepository;

    @Autowired
    private ShopOutboxJpaRepository shopOutboxJpaRepository;

    @Autowired
    private ShopEventFactory shopEventFactory;

    @Test
    void 상태변경_구독_구독취소_이벤트를_common_event_형식으로_다시_읽을_수_있다() {
        ShopModel shop = saveShop();
        String user = UUID.randomUUID().toString();

        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopSubscriptionService.subscribe(shop.getShopUuid(), user);
        shopSubscriptionService.unsubscribe(shop.getShopUuid(), user);

        List<ShopOutbox> rows = outboxOf(shop.getShopUuid());
        assertThat(rows).extracting(ShopOutbox::getEventType).containsExactly(
                ShopEventType.STATUS_CHANGED, ShopEventType.SUBSCRIBED, ShopEventType.UNSUBSCRIBED);
        assertThat(rows).allSatisfy(row -> {
            assertThat(row.getAggregateType()).isEqualTo(AggregateType.SHOP.name());
            assertThat(row.getAggregateUuid()).isEqualTo(shop.getShopUuid());
            assertThat(EventJson.readEventType(row.getPayload())).isEqualTo(row.getEventType());
            assertThat(EventJson.readEventId(row.getPayload())).isEqualTo(row.getEventId());
        });

        ShopStatusChangedEvent changed = EventJson.fromJson(rows.get(0).getPayload(), ShopStatusChangedEvent.class).payload();
        assertThat(changed.shopUuid()).hasToString(shop.getShopUuid());
        assertThat(changed.previousStatus()).isEqualTo(com.msa.common.event.shop.ShopStatus.PENDING);
        assertThat(changed.currentStatus()).isEqualTo(com.msa.common.event.shop.ShopStatus.ACTIVE);
        assertThat(changed.changedAt()).isNotNull();

        // notification-service가 테스트 토픽에서 이미 이 방식으로 ShopSubscribed를 읽고 있음
        ShopSubscribedEvent subscribed = EventJson.fromJson(rows.get(1).getPayload(), ShopSubscribedEvent.class).payload();
        assertThat(subscribed.userUuid()).hasToString(user);
        assertThat(subscribed.subscribedAt()).isNotNull();

        ShopUnsubscribedEvent unsubscribed = EventJson.fromJson(rows.get(2).getPayload(), ShopUnsubscribedEvent.class).payload();
        assertThat(unsubscribed.userUuid()).hasToString(user);
        assertThat(unsubscribed.unsubscribedAt()).isNotNull();
    }

    @Test
    void 개설_수정_이벤트도_Envelope_JSON을_거쳐_필드가_그대로_유지된다() {
        ShopModel shop = saveShop();
        String owner = UUID.randomUUID().toString();

        ShopCreatedEvent created = roundTrip(shopEventFactory.created(shop, owner), ShopCreatedEvent.class);
        assertThat(created.ownerUuid()).hasToString(owner);
        assertThat(created.shopName()).isEqualTo(shop.getShopName());
        assertThat(created.shopStatus()).isEqualTo("PENDING");

        ShopUpdatedEvent updated = roundTrip(shopEventFactory.updated(shop), ShopUpdatedEvent.class);
        assertThat(updated.shopUuid()).hasToString(shop.getShopUuid());
        assertThat(updated.shopName()).isEqualTo(shop.getShopName());
        assertThat(updated.logoUrl()).isNull();
    }

    @Test
    void 초대코드로_직원이_참여해도_이벤트는_발행되지_않는다() {
        ShopModel shop = saveShop();
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), UUID.randomUUID().toString()));
        int before = outboxOf(shop.getShopUuid()).size();

        String code = shopInvitationService.getInvitationCode(shop.getShopUuid()).invitationCode();
        shopInvitationService.acceptInvitation(code, UUID.randomUUID().toString());

        // common-event의 ShopStaffInvited(invitedUserUuid, inviterUuid)는 "특정 사람 초대" 모델이라
        // 코드를 만들 때는 대상자가 없고, 참여 시점에는 초대한 사람이 없음 → 현재 흐름과 맞지 않아 발행하지 않음
        assertThat(outboxOf(shop.getShopUuid())).hasSize(before);
    }

    @Test
    void Shop_이벤트_토픽은_common_event의_shop_events다() {
        assertThat(EventTopics.SHOP_EVENTS).isEqualTo("shop.events");
    }

    private <T extends com.msa.common.event.shop.ShopEvent> T roundTrip(T payload, Class<T> type) {
        String json = EventJson.toJson(EventEnvelope.of(payload));
        EventEnvelope<T> read = EventJson.fromJson(json, type);
        assertThat(read.eventType()).isEqualTo(payload.eventType());
        assertThat(read.aggregateUuid()).isEqualTo(payload.aggregateUuid());
        return read.payload();
    }

    private List<ShopOutbox> outboxOf(String shopUuid) {
        return shopOutboxJpaRepository.findAll().stream()
                .filter(row -> shopUuid.equals(row.getAggregateUuid()))
                .sorted((a, b) -> Long.compare(a.getOutboxId(), b.getOutboxId()))
                .toList();
    }

    private ShopModel saveShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
    }
}
