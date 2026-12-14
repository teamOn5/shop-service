package com.teamon5.livepick.shop.event;

import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.service.ShopReadSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

// shop.events 수신 → MongoDB Read DB 동기화
// 이벤트 내용(payload)은 쓰지 않고 "어느 쇼핑몰이 바뀌었는지"만 보고 MySQL에서 다시 읽어 반영
// 실패하면 KafkaConsumerConfig의 재시도·대기 설정에 따라 다시 처리
@Slf4j
@Component
@RequiredArgsConstructor
public class ShopReadDbSyncListener {

    static final String LISTENER_ID = "shopReadDbSync";

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final ShopReadSyncService shopReadSyncService;

    @KafkaListener(
            id = LISTENER_ID,
            topics = EventTopics.SHOP_EVENTS,
            groupId = "${shop.read-db.sync.group-id:shop-service-read-db}",
            autoStartup = "${shop.read-db.sync.enabled:true}",
            // 처음 붙는 Consumer Group이면 토픽의 처음부터 읽음 (그 전 이벤트도 반영)
            properties = "auto.offset.reset=earliest"
    )
    public void onShopEvent(ConsumerRecord<String, String> record) {
        String shopUuid = resolveShopUuid(record);

        if (shopUuid == null) {
            log.warn("Read DB 동기화: 쇼핑몰 UUID를 알 수 없는 메시지라 건너뜁니다. offset={}, partition={}",
                    record.offset(), record.partition());
            return;
        }

        ShopReadSyncResult result = shopReadSyncService.syncShop(shopUuid);

        log.debug("Read DB 동기화 {}: shopUuid={}, eventType={}", result, shopUuid, eventTypeOf(record.value()));
    }

    // 메시지 key = shopUuid (Outbox Relay가 aggregate_uuid로 보냄), key가 없으면 Envelope의 aggregateUuid 사용
    // 수정: 최종 실패 기록(KafkaConsumerConfig)에서도 같은 규칙으로 쇼핑몰을 찾도록 공개
    public static String resolveShopUuid(ConsumerRecord<?, ?> record) {
        if (record.key() != null && !record.key().toString().isBlank()) {
            return record.key().toString();
        }

        if (record.value() == null) {
            return null;
        }

        try {
            String aggregateUuid = JSON_MAPPER.readTree(record.value().toString()).path("aggregateUuid").asString(null);
            return aggregateUuid == null || aggregateUuid.isBlank() ? null : aggregateUuid;
        } catch (JacksonException | IllegalArgumentException exception) {
            return null;
        }
    }

    private static String eventTypeOf(String json) {
        try {
            return EventJson.readEventType(json);
        } catch (RuntimeException exception) {
            return "unknown";
        }
    }
}
