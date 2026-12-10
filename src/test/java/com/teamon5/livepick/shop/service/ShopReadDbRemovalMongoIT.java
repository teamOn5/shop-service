package com.teamon5.livepick.shop.service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopOutboxJpaRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Read DB 문서 제거·Outbox 정리 후 백필·고아 문서 정리를 실제 Mongo로 확인
// MySQL은 테스트용 H2, MongoDB는 로컬 Mongo의 임시 DB(shop_read_removal_it_*)를 쓰고 끝나면 그 DB만 지움
// 실행: SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*ShopReadDbRemovalMongoIT"
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@ActiveProfiles("test")
class ShopReadDbRemovalMongoIT {

    private static final String DATABASE = "shop_read_removal_it_" + UUID.randomUUID().toString().substring(0, 8);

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
    private ShopReadSyncService shopReadSyncService;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopListReadRepository shopListReadRepository;

    @Autowired
    private ShopOutboxJpaRepository shopOutboxJpaRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void clearCollection() {
        mongoTemplate.getCollection(ShopListRead.COLLECTION).deleteMany(new Document());
    }

    @Test
    void 삭제된_쇼핑몰은_Read_DB_문서를_제거한다() {
        ShopModel shop = activeShop();
        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.SYNCED);

        shopRepository.save(deletedCopy(shop));

        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.REMOVED);
        assertThat(shopListReadRepository.findByShopUuid(shop.getShopUuid())).isEmpty();

        // 다시 받아도(중복 이벤트) 지울 문서가 없을 뿐 오류 없음
        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.DELETED_SKIPPED);
    }

    @Test
    void MySQL에_없는_쇼핑몰의_문서는_제거하고_더_최신_버전_문서는_지우지_않는다() {
        String unknownUuid = UUID.randomUUID().toString();
        insertDocument(900_001L, unknownUuid, "고아 문서", 0L);

        assertThat(shopReadSyncService.syncShop(unknownUuid)).isEqualTo(ShopReadSyncResult.REMOVED);
        assertThat(countByUuid(unknownUuid)).isZero();

        // 저장된 버전(10)이 이번 버전(5)보다 크면 제거하지 않음
        String newerUuid = UUID.randomUUID().toString();
        insertDocument(900_002L, newerUuid, "최신 문서", 10L);
        assertThat(shopListReadRepository.deleteByShopUuid(newerUuid, 5L)).isFalse();
        assertThat(countByUuid(newerUuid)).isEqualTo(1);
    }

    @Test
    void Outbox가_정리된_뒤에도_백필이_문서를_MySQL_값으로_바로잡는다() {
        ShopModel shop = activeShop();
        shopReadSyncService.syncShop(shop.getShopUuid());

        // Read DB가 어긋난 상태(이름이 다르고 버전은 42)에서 Outbox 행이 보관 기간이 지나 모두 정리된 상황
        mongoTemplate.getCollection(ShopListRead.COLLECTION).updateOne(
                new Document("_id", shop.getShopId()),
                new Document("$set", new Document("shop_name", "어긋난 이름").append("sync_version", 42L)));
        shopOutboxJpaRepository.deleteAll();

        // 예전에는 MySQL 버전 0 < 저장 버전 42 라서 STALE_SKIPPED로 영원히 고칠 수 없었음
        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.SYNCED);

        Document document = mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .find(new Document("_id", shop.getShopId())).first();
        assertThat(document.getString("shop_name")).isEqualTo(shop.getShopName());
        assertThat(document.getLong("sync_version")).isEqualTo(42L);
    }

    @Test
    void 저장된_버전이_바뀌었으면_Outbox_정리_경로에서도_덮어쓰지_않는다() {
        ShopModel shop = activeShop();
        shopReadSyncService.syncShop(shop.getShopUuid());
        ShopListReadModel stale = shopListReadRepository.findByShopUuid(shop.getShopUuid()).orElseThrow();

        mongoTemplate.getCollection(ShopListRead.COLLECTION).updateOne(
                new Document("_id", shop.getShopId()), new Document("$set", new Document("sync_version", 50L)));

        // 읽어 둔 버전(42)과 지금 버전(50)이 다르면 반영하지 않음 (그 사이 Consumer가 최신 값을 쓴 경우)
        assertThat(shopListReadRepository.upsertShopFieldsIfVersionUnchanged(stale, 42L)).isFalse();
        assertThat(shopListReadRepository.upsertShopFieldsIfVersionUnchanged(stale, 50L)).isTrue();
    }

    @Test
    void 백필은_MySQL에_없는_고아_문서를_제거하고_여러_번_실행해도_결과가_같다() {
        ShopModel shop = activeShop();
        String orphanUuid = UUID.randomUUID().toString();
        insertDocument(900_003L, orphanUuid, "고아 문서", 3L);

        ShopReadDbBackfillRunner runner = new ShopReadDbBackfillRunner(
                shopRepository, shopListReadRepository, shopReadSyncService, 2);

        ShopReadDbBackfillRunner.BackfillResult first = runner.backfill();
        assertThat(first.removed()).isEqualTo(1);
        assertThat(countByUuid(orphanUuid)).isZero();
        assertThat(shopListReadRepository.findByShopUuid(shop.getShopUuid())).isPresent();

        ShopReadDbBackfillRunner.BackfillResult second = runner.backfill();
        assertThat(second.removed()).isZero();
        assertThat(second.failed()).isZero();
        assertThat(mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .countDocuments(new Document("shop_uuid", shop.getShopUuid()))).isEqualTo(1);
    }

    // [추가 2026-12-10] 쇼핑몰 좋아요 기능 제거: 새 문서에 like_count를 만들지 않고, 예전 문서에 남은 like_count가 있어도 읽기·동기화가 깨지지 않는지 확인
    @Test
    void 쇼핑몰_좋아요_수_like_count는_새로_만들지_않고_예전_문서에_남아_있어도_읽을_수_있다() {
        ShopModel shop = activeShop();
        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.SYNCED);

        Document created = mongoTemplate.getCollection(ShopListRead.COLLECTION)
                .find(new Document("_id", shop.getShopId())).first();
        assertThat(created).doesNotContainKey("like_count").doesNotContainKey("likeCount");
        // 다른 서비스 몫 초기값은 그대로 만든다
        assertThat(created).containsKeys("product_count", "category_list");

        // DEV에 남아 있는 예전 문서처럼 like_count가 있는 상태
        mongoTemplate.getCollection(ShopListRead.COLLECTION).updateOne(
                new Document("_id", shop.getShopId()), new Document("$set", new Document("like_count", 0L)));

        assertThat(shopListReadRepository.findByShopUuid(shop.getShopUuid())).isPresent();
        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isNotNull();
        assertThat(shopListReadRepository.findByShopUuid(shop.getShopUuid())).isPresent();
    }

    private ShopModel activeShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, "소개", "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        return shopRepository.findByShopUuid(shop.getShopUuid()).orElseThrow();
    }

    private static ShopModel deletedCopy(ShopModel shop) {
        return ShopModel.builder()
                .shopId(shop.getShopId())
                .shopUuid(shop.getShopUuid())
                .shopName(shop.getShopName())
                .shopDescription(shop.getShopDescription())
                .shopUrl(shop.getShopUrl())
                .shopStatus(shop.getShopStatus())
                .createdAt(shop.getCreatedAt())
                .updatedAt(shop.getUpdatedAt())
                .deletedAt(LocalDateTime.now())
                .build();
    }

    private void insertDocument(long shopId, String shopUuid, String shopName, long syncVersion) {
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(new Document("_id", shopId)
                .append("shop_uuid", shopUuid)
                .append("shop_name", shopName)
                .append("shop_status", "ACTIVE")
                .append("sync_version", syncVersion));
    }

    private long countByUuid(String shopUuid) {
        return mongoTemplate.getCollection(ShopListRead.COLLECTION).countDocuments(new Document("shop_uuid", shopUuid));
    }
}
