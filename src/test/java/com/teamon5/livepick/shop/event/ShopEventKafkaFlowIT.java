package com.teamon5.livepick.shop.event;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.shop.ShopEventType;
import com.msa.common.event.shop.ShopSubscribedEvent;
import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopReadSyncService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

// 실제 흐름: 업무 API → MySQL(H2)+Outbox → Relay → Kafka(shop.events, 내장 브로커) → Consumer → MySQL 재조회 → MongoDB
// MongoDB는 로컬 Mongo의 임시 DB(shop_event_flow_it_*)를 쓰고 끝나면 그 DB만 지움
// 실행: SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*ShopEventKafkaFlowIT"
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
@EmbeddedKafka(partitions = 1, topics = EventTopics.SHOP_EVENTS)
@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "shop.outbox.relay.enabled=true",
        "shop.outbox.relay.fixed-delay-ms=200",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=true",
        "shop.read-db.sync.retry.enabled=false",
        "shop.read-db.index.enabled=true"
})
@ActiveProfiles("test")
class ShopEventKafkaFlowIT {

    private static final String DATABASE = "shop_event_flow_it_" + UUID.randomUUID().toString().substring(0, 8);
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    @DynamicPropertySource
    static void mongo(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri", () -> System.getenv("SHOP_IT_MONGO_URI"));
        registry.add("spring.mongodb.database", () -> DATABASE);
    }

    @AfterAll
    static void dropTemporaryDatabase() {
        try (MongoClient client = MongoClients.create(System.getenv("SHOP_IT_MONGO_URI"))) {
            client.getDatabase(DATABASE).drop();
        }
    }

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopSubscriptionService shopSubscriptionService;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @MockitoSpyBean
    private ShopReadSyncService shopReadSyncService;

    @Test
    void 구독_구독취소가_Kafka를_거쳐_Read_DB_구독자_수에_반영되고_메시지는_common_event_형식이다() {
        ShopModel shop = activeShop();
        String user = UUID.randomUUID().toString();

        shopSubscriptionService.subscribe(shop.getShopUuid(), user);
        await().atMost(TIMEOUT).until(() -> Long.valueOf(1L).equals(subscriberCount(shop.getShopId())));

        shopSubscriptionService.unsubscribe(shop.getShopUuid(), user);
        await().atMost(TIMEOUT).until(() -> Long.valueOf(0L).equals(subscriberCount(shop.getShopId())));

        // 다른 서비스(예: notification) 입장에서 토픽의 실제 메시지를 읽어 확인
        List<ConsumerRecord<String, String>> records = recordsOf(shop.getShopUuid());
        assertThat(records).extracting(record -> EventJson.readEventType(record.value()))
                .containsSubsequence(ShopEventType.STATUS_CHANGED, ShopEventType.SUBSCRIBED, ShopEventType.UNSUBSCRIBED);
        ConsumerRecord<String, String> subscribedRecord = records.stream()
                .filter(record -> ShopEventType.SUBSCRIBED.equals(EventJson.readEventType(record.value())))
                .findFirst().orElseThrow();
        assertThat(subscribedRecord.key()).isEqualTo(shop.getShopUuid());
        ShopSubscribedEvent subscribed = EventJson.fromJson(subscribedRecord.value(), ShopSubscribedEvent.class).payload();
        assertThat(subscribed.userUuid()).hasToString(user);
    }

    @Test
    void 같은_메시지를_다시_받아도_문서는_하나이고_버전은_그대로다() {
        ShopModel shop = activeShop();
        await().atMost(TIMEOUT).until(() -> document(shop.getShopId()) != null);
        long version = document(shop.getShopId()).getLong("sync_version");
        ConsumerRecord<String, String> original = recordsOf(shop.getShopUuid()).get(0);

        AtomicInteger before = new AtomicInteger(syncCalls(shop.getShopUuid()));
        kafkaTemplate.send(EventTopics.SHOP_EVENTS, original.key(), original.value());
        kafkaTemplate.send(EventTopics.SHOP_EVENTS, original.key(), original.value());
        await().atMost(TIMEOUT).until(() -> syncCalls(shop.getShopUuid()) >= before.get() + 2);

        assertThat(mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .countDocuments(new Document("shop_uuid", shop.getShopUuid()))).isEqualTo(1);
        assertThat(document(shop.getShopId()).getLong("sync_version")).isEqualTo(version);
    }

    @Test
    void 처리_중_오류가_나면_재시도해서_결국_반영한다() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "재시도" + suffix, null, "retry-" + suffix, null, null, null, null, null));

        // 이 쇼핑몰은 처음 두 번 Mongo 반영 중 오류가 난 것처럼 실패시킴
        AtomicInteger failures = new AtomicInteger();
        doAnswer(invocation -> {
            if (failures.getAndIncrement() < 2) {
                throw new IllegalStateException("일시적인 Mongo 오류 (테스트)");
            }
            return invocation.callRealMethod();
        }).when(shopReadSyncService).syncShop(eq(shop.getShopUuid()));

        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);

        await().atMost(TIMEOUT).until(() -> document(shop.getShopId()) != null);
        verify(shopReadSyncService, atLeast(3)).syncShop(shop.getShopUuid());
        assertThat(document(shop.getShopId()).getString("shop_status")).isEqualTo("ACTIVE");
    }

    private ShopModel activeShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        return shop;
    }

    private int syncCalls(String shopUuid) {
        return (int) org.mockito.Mockito.mockingDetails(shopReadSyncService).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals("syncShop"))
                .filter(invocation -> shopUuid.equals(invocation.getArgument(0)))
                .count();
    }

    private Long subscriberCount(Long shopId) {
        Document document = document(shopId);
        return document == null ? null : ((Number) document.get("subscriber_count")).longValue();
    }

    private Document document(Long shopId) {
        return mongoTemplate.getCollection(ShopListRead.COLLECTION).find(new Document("_id", shopId)).first();
    }

    // 다른 서비스처럼 별도 Consumer Group으로 토픽 전체를 읽음
    private List<ConsumerRecord<String, String>> recordsOf(String shopUuid) {
        Map<String, Object> props = KafkaTestUtils.consumerProps(embeddedKafka, "contract-check-" + UUID.randomUUID(), false);
        props.put("auto.offset.reset", "earliest");
        List<ConsumerRecord<String, String>> result = new ArrayList<>();
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                props, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            embeddedKafka.consumeFromAnEmbeddedTopic(consumer, EventTopics.SHOP_EVENTS);
            KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(5)).forEach(record -> {
                if (shopUuid.equals(record.key())) {
                    result.add(record);
                }
            });
        }
        return result;
    }
}
