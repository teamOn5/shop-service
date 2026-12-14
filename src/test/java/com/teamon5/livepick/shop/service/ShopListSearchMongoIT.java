package com.teamon5.livepick.shop.service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.teamon5.livepick.shop.dto.response.ShopListReadResponse;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// [추가 2026-12-11] 쇼핑몰 검색어 조건을 실제 Mongo(임시 DB)로 확인
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@ActiveProfiles("test")
class ShopListSearchMongoIT {

    private static final String DATABASE = "shop_search_it_" + UUID.randomUUID().toString().substring(0, 8);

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
    private ShopListReadService shopListReadService;

    @Test
    void 이름과_설명에서_글자_그대로_찾고_숨긴_상태는_빼고_센다() {
        save(1L, "Mono Studio", null, ShopStatus.ACTIVE);
        save(2L, "하루상점", "mono 감성 소품", ShopStatus.INACTIVE);
        save(3L, "Mono 대기", null, ShopStatus.PENDING);
        save(4L, "다른 가게", "a.c", ShopStatus.ACTIVE);
        save(5L, "abc 가게", null, ShopStatus.ACTIVE);

        assertThat(search(null, " MONO ", 20)).containsExactlyInAnyOrder("Mono Studio", "하루상점");
        assertThat(search(ShopStatus.ACTIVE, "mono", 20)).containsExactly("Mono Studio");
        assertThat(search(null, "a.c", 20)).containsExactly("다른 가게");
        assertThat(search(null, "  ", 20)).hasSize(4);
        assertThat(shopListReadService.getShopListReads(null, "mono", 0, 1).getTotalElements()).isEqualTo(2);
    }

    private java.util.List<String> search(ShopStatus status, String keyword, int size) {
        return shopListReadService.getShopListReads(status, keyword, 0, size)
                .map(ShopListReadResponse::shopName)
                .getContent();
    }

    private void save(Long id, String name, String description, ShopStatus status) {
        shopListReadService.saveShopListRead(ShopListReadModel.builder()
                .shopId(id)
                .shopUuid(UUID.randomUUID().toString())
                .shopName(name)
                .shopDescription(description)
                .shopStatus(status)
                .build());
    }
}
