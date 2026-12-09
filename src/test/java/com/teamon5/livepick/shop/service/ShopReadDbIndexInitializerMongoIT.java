package com.teamon5.livepick.shop.service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// 실제 MongoDB로 인덱스 생성 확인 (CI에는 Mongo가 없어 건너뜀)
// 실행: SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*ShopReadDbIndexInitializerMongoIT"
// 테스트마다 임시 DB(shop_read_index_it_*)를 만들고 끝나면 그 임시 DB만 지움. 기존 shop_read_db는 건드리지 않음
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
class ShopReadDbIndexInitializerMongoIT {

    private MongoClient client;
    private String databaseName;
    private MongoTemplate mongoTemplate;
    private MongoCollection<Document> collection;

    @BeforeEach
    void setUp() {
        client = MongoClients.create(System.getenv("SHOP_IT_MONGO_URI"));
        databaseName = "shop_read_index_it_" + UUID.randomUUID().toString().substring(0, 8);
        mongoTemplate = new MongoTemplate(client, databaseName);
        collection = client.getDatabase(databaseName).getCollection(ShopReadDbIndexInitializer.COLLECTION);
    }

    @AfterEach
    void tearDown() {
        client.getDatabase(databaseName).drop();
        client.close();
    }

    @Test
    void 기존_문서를_그대로_두고_인덱스_2개를_만든다_여러번_실행해도_같다() {
        // 예전 구조(logo_url, sync_version 없음)와 지금 구조 문서가 섞여 있는 상태
        collection.insertMany(List.of(
                new Document("_id", 1L).append("shop_uuid", "uuid-1").append("shop_status", "ACTIVE")
                        .append("logo_url", "old").append("updated_at", new Date()),
                new Document("_id", 2L).append("shop_uuid", "uuid-2").append("shop_status", "CLOSED")
                        .append("logo_key", "shops/2/logo.png").append("sync_version", 7L).append("updated_at", new Date())
        ));
        List<Document> before = collection.find().into(new ArrayList<>());

        ShopReadDbIndexInitializer initializer = new ShopReadDbIndexInitializer(mongoTemplate);
        List<String> first = initializer.createIndexes();
        List<String> second = initializer.createIndexes();

        assertThat(first).containsExactly(
                ShopReadDbIndexInitializer.SHOP_UUID_INDEX, ShopReadDbIndexInitializer.STATUS_UPDATED_AT_INDEX);
        assertThat(second).isEqualTo(first);

        List<Document> indexes = collection.listIndexes().into(new ArrayList<>());
        Document uuidIndex = indexes.stream()
                .filter(i -> ShopReadDbIndexInitializer.SHOP_UUID_INDEX.equals(i.getString("name"))).findFirst().orElseThrow();
        assertThat(uuidIndex.getBoolean("unique")).isTrue();
        assertThat(indexes).extracting(i -> i.getString("name"))
                .contains(ShopReadDbIndexInitializer.STATUS_UPDATED_AT_INDEX);

        assertThat(collection.find().into(new ArrayList<>())).isEqualTo(before);
    }

    @Test
    void shop_uuid가_중복이면_unique_인덱스만_건너뛰고_문서는_보존한다() {
        collection.insertMany(List.of(
                new Document("_id", 1L).append("shop_uuid", "dup").append("shop_status", "ACTIVE"),
                new Document("_id", 2L).append("shop_uuid", "dup").append("shop_status", "ACTIVE")
        ));

        List<String> created = new ShopReadDbIndexInitializer(mongoTemplate).createIndexes();

        assertThat(created).containsExactly(ShopReadDbIndexInitializer.STATUS_UPDATED_AT_INDEX);
        assertThat(collection.countDocuments()).isEqualTo(2);
    }
}
