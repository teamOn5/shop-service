package com.teamon5.livepick.shop.event;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.msa.common.event.EventTopics;
import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopService;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

// 실제 흐름 확인: 쇼핑몰 변경 → Outbox → Relay → Kafka(shop.events, 내장 브로커) → 리스너 → MongoDB 부분 갱신
// MongoDB는 실제 로컬 Mongo의 임시 DB(shop_read_kafka_it_*)를 쓰고 끝나면 그 DB만 지움 (기존 shop_read_db 미사용)
// 실행: SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*ShopReadDbKafkaSyncIT"
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
@EmbeddedKafka(partitions = 1, topics = EventTopics.SHOP_EVENTS)
@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "shop.outbox.relay.enabled=true",
        "shop.outbox.relay.fixed-delay-ms=200",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=true",
        "shop.read-db.index.enabled=true"
})
@ActiveProfiles("test")
class ShopReadDbKafkaSyncIT {

    private static final String DATABASE = "shop_read_kafka_it_" + UUID.randomUUID().toString().substring(0, 8);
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
    private ShopRepository shopRepository;

    @Autowired
    private ShopListReadRepository shopListReadRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void 상태변경_이벤트가_Kafka를_거쳐_Read_DB에_반영되고_오래된_버전은_덮어쓰지_못한다() {
        ShopModel shop = saveShop();
        String shopUuid = shop.getShopUuid();

        // 1) 승인(PENDING → ACTIVE): ShopStatusChanged 발행 → Read DB 문서 생성
        shopService.changeStatusByAdmin(shopUuid, ShopStatus.ACTIVE);
        ShopListReadModel afterActive = awaitStatus(shopUuid, ShopStatus.ACTIVE);
        assertThat(afterActive.getShopName()).isEqualTo(shop.getShopName());
        assertThat(afterActive.getProductCount()).isZero();
        long firstVersion = syncVersion(shop.getShopId());

        // 2) 정지(ACTIVE → SUSPENDED): 같은 문서가 부분 갱신되고 버전이 올라감
        shopService.changeStatusByAdmin(shopUuid, ShopStatus.SUSPENDED);
        awaitStatus(shopUuid, ShopStatus.SUSPENDED);
        long secondVersion = syncVersion(shop.getShopId());
        assertThat(secondVersion).isGreaterThan(firstVersion);

        // 3) 늦게 도착한 오래된 버전(ACTIVE)은 반영되지 않음
        boolean applied = shopListReadRepository.upsertShopFields(afterActive, firstVersion);
        assertThat(applied).isFalse();
        assertThat(shopListReadRepository.findByShopUuid(shopUuid).orElseThrow().getShopStatus())
                .isEqualTo(ShopStatus.SUSPENDED);
        assertThat(syncVersion(shop.getShopId())).isEqualTo(secondVersion);

        // 4) 같은 버전을 다시 받아도(중복 이벤트) 결과가 같음
        ShopListReadModel current = shopListReadRepository.findByShopUuid(shopUuid).orElseThrow();
        assertThat(shopListReadRepository.upsertShopFields(current, secondVersion)).isTrue();
        assertThat(mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .countDocuments(new Document("shop_uuid", shopUuid))).isEqualTo(1);
    }

    private ShopListReadModel awaitStatus(String shopUuid, ShopStatus status) {
        await().atMost(TIMEOUT).pollInterval(Duration.ofMillis(200)).until(() ->
                shopListReadRepository.findByShopUuid(shopUuid)
                        .map(read -> read.getShopStatus() == status)
                        .orElse(false));
        return shopListReadRepository.findByShopUuid(shopUuid).orElseThrow();
    }

    private long syncVersion(Long shopId) {
        Document document = mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .find(new Document("_id", shopId)).first();
        assertThat(document).isNotNull();
        return document.getLong("sync_version");
    }

    private ShopModel saveShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
    }
}
