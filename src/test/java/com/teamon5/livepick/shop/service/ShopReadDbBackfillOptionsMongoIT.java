package com.teamon5.livepick.shop.service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// [추가 2026-12-10] 백필 옵션(remove-orphans) 동작을 실제 Mongo로 확인
// - 고아 문서 제거를 끄면 기존 문서를 하나도 지우지 않는지
// - Shop 관리 필드만 갱신하고 다른 필드(상품 수·카테고리·Shop이 모르는 필드)는 보존하는지
// - like_count를 새로 만들지 않는지
// - 두 번 실행해도 결과가 같고 중복 문서가 없는지
// - 일부 쇼핑몰이 실패해도 나머지는 진행되고, 다시 실행하면 채워지는지
// MySQL은 테스트용 H2, MongoDB는 로컬 Mongo의 임시 DB(shop_backfill_opt_it_*)를 쓰고 끝나면 그 DB만 지움
// 실행: SHOP_IT_MONGO_URI=mongodb://localhost:27017 ./gradlew test --tests "*ShopReadDbBackfillOptionsMongoIT"
@EnabledIfEnvironmentVariable(named = "SHOP_IT_MONGO_URI", matches = ".+")
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@ActiveProfiles("test")
class ShopReadDbBackfillOptionsMongoIT {

    private static final String DATABASE = "shop_backfill_opt_it_" + UUID.randomUUID().toString().substring(0, 8);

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
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void clearCollection() {
        mongoTemplate.getCollection(ShopListRead.COLLECTION).deleteMany(new Document());
    }

    @Test
    void 고아_문서_제거를_끄면_MySQL에_없는_기존_문서도_지우지_않는다() {
        ShopModel shop = activeShop();
        String orphanUuid = UUID.randomUUID().toString();
        insertForeignDocument(900_101L, orphanUuid);

        ShopReadDbBackfillRunner.BackfillResult result = runner(false).backfill();

        assertThat(result.removed()).isZero();
        assertThat(countByUuid(orphanUuid)).isEqualTo(1);
        // 고아 문서 내용도 그대로
        Document orphan = findById(900_101L);
        assertThat(orphan.getString("shop_name")).isEqualTo("다른 환경 문서");
        assertThat(orphan.getLong("product_count")).isEqualTo(7L);
        assertThat(orphan.getLong("like_count")).isEqualTo(3L);
        // MySQL 쇼핑몰은 채워짐
        assertThat(countByUuid(shop.getShopUuid())).isEqualTo(1);
    }

    @Test
    void 고아_문서_제거를_켜면_기존_동작대로_MySQL에_없는_문서를_제거한다() {
        activeShop();
        String orphanUuid = UUID.randomUUID().toString();
        insertForeignDocument(900_102L, orphanUuid);

        // 기존 4개 인자 생성자 = 기본값(제거 켬)과 같음
        ShopReadDbBackfillRunner.BackfillResult result = new ShopReadDbBackfillRunner(
                shopRepository, shopListReadRepository, shopReadSyncService, 2).backfill();

        assertThat(result.removed()).isEqualTo(1);
        assertThat(countByUuid(orphanUuid)).isZero();
    }

    @Test
    void 기존_문서는_Shop_관리_필드만_갱신하고_다른_필드와_like_count_없는_상태를_보존한다() {
        ShopModel shop = activeShop();
        // 백필 전에 다른 서비스 몫 필드와 Shop이 모르는 필드가 들어 있는 기존 문서 (sync_version 없음 = 예전 문서)
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(new Document("_id", shop.getShopId())
                .append("shop_uuid", shop.getShopUuid())
                .append("shop_name", "예전 이름")
                .append("shop_status", "PENDING")
                .append("product_count", 12L)
                .append("category_list", List.of("의류", "잡화"))
                .append("rating", 4.5));

        runner(false).backfill();

        Document document = findById(shop.getShopId());
        // Shop 관리 필드는 MySQL 값으로 갱신
        assertThat(document.getString("shop_name")).isEqualTo(shop.getShopName());
        assertThat(document.getString("shop_status")).isEqualTo(ShopStatus.ACTIVE.name());
        assertThat(document).containsKey("sync_version");
        // Shop이 관리하지 않는 필드는 그대로
        assertThat(document.getLong("product_count")).isEqualTo(12L);
        assertThat(document.getList("category_list", String.class)).containsExactly("의류", "잡화");
        assertThat(document.getDouble("rating")).isEqualTo(4.5);
        // like_count는 새로 만들지 않음
        assertThat(document).doesNotContainKey("like_count").doesNotContainKey("likeCount");
    }

    @Test
    void 새로_만든_문서에는_like_count가_없고_두_번_실행해도_결과가_같으며_중복이_없다() {
        ShopModel first = activeShop();
        ShopModel second = activeShop();

        ShopReadDbBackfillRunner.BackfillResult firstRun = runner(false).backfill();
        Document before = findById(first.getShopId());
        long totalBefore = totalDocuments();

        ShopReadDbBackfillRunner.BackfillResult secondRun = runner(false).backfill();
        Document after = findById(first.getShopId());

        assertThat(firstRun.failed()).isZero();
        assertThat(secondRun.failed()).isZero();
        assertThat(totalDocuments()).isEqualTo(totalBefore);
        assertThat(countByUuid(first.getShopUuid())).isEqualTo(1);
        assertThat(countByUuid(second.getShopUuid())).isEqualTo(1);
        assertThat(after).isEqualTo(before);
        assertThat(after).doesNotContainKey("like_count").doesNotContainKey("likeCount");
    }

    @Test
    void 일부_쇼핑몰이_실패해도_나머지는_채우고_다시_실행하면_실패한_쇼핑몰도_채운다() {
        ShopModel ok = activeShop();
        ShopModel broken = activeShop();
        List<String> attempted = new ArrayList<>();

        // 한 쇼핑몰만 동기화 중 예외 (Mongo 일시 오류 등)
        ShopReadSyncService flaky = shopUuid -> {
            attempted.add(shopUuid);
            if (shopUuid.equals(broken.getShopUuid())) {
                throw new IllegalStateException("일시 오류");
            }
            return shopReadSyncService.syncShop(shopUuid);
        };

        ShopReadDbBackfillRunner.BackfillResult partial = new ShopReadDbBackfillRunner(
                shopRepository, shopListReadRepository, flaky, 1, false).backfill();

        assertThat(partial.failed()).isEqualTo(1);
        assertThat(attempted).contains(ok.getShopUuid(), broken.getShopUuid());
        assertThat(countByUuid(ok.getShopUuid())).isEqualTo(1);
        assertThat(countByUuid(broken.getShopUuid())).isZero();

        // 재실행 (정상)
        ShopReadDbBackfillRunner.BackfillResult retry = runner(false).backfill();

        assertThat(retry.failed()).isZero();
        assertThat(countByUuid(broken.getShopUuid())).isEqualTo(1);
        assertThat(countByUuid(ok.getShopUuid())).isEqualTo(1);
    }

    @Test
    void 동기화_결과가_SYNCED가_아니어도_실패로_세지_않고_다음으로_넘어간다() {
        ShopModel shop = activeShop();
        ShopReadSyncService skipping = shopUuid -> ShopReadSyncResult.STALE_SKIPPED;

        ShopReadDbBackfillRunner.BackfillResult result = new ShopReadDbBackfillRunner(
                shopRepository, shopListReadRepository, skipping, 100, false).backfill();

        assertThat(result.failed()).isZero();
        assertThat(result.skipped()).isGreaterThanOrEqualTo(1);
        assertThat(countByUuid(shop.getShopUuid())).isZero();
    }

    // [추가 2026-12-10] 식별자 충돌: 같은 _id에 다른 shop_uuid 문서가 있으면 덮어쓰지 않고 conflicted로 센다
    @Test
    void 같은_ID에_다른_shop_uuid_문서가_있으면_덮어쓰지_않고_충돌로_세며_다시_실행해도_같다() {
        ShopModel conflictShop = activeShop();
        ShopModel normalShop = activeShop();
        String foreignUuid = UUID.randomUUID().toString();
        Document foreign = new Document("_id", conflictShop.getShopId())
                .append("shop_uuid", foreignUuid)
                .append("shop_name", "다른 환경 쇼핑몰")
                .append("shop_status", "ACTIVE")
                .append("product_count", 9L)
                .append("like_count", 2L)
                .append("sync_version", 5L);
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(foreign);

        ShopReadDbBackfillRunner.BackfillResult first = runner(false).backfill();
        ShopReadDbBackfillRunner.BackfillResult second = runner(false).backfill();

        // 충돌은 실패·일반 건너뛰기와 따로 셈, 두 번 실행해도 같음
        assertThat(first.conflicted()).isEqualTo(1);
        assertThat(first.failed()).isZero();
        assertThat(second.conflicted()).isEqualTo(1);
        // 기존 문서는 필드 하나까지 그대로
        assertThat(findById(conflictShop.getShopId())).isEqualTo(foreign);
        // 이 쇼핑몰 UUID로 새 문서도 만들지 않음 (중복 없음)
        assertThat(countByUuid(conflictShop.getShopUuid())).isZero();
        // 다른 쇼핑몰은 정상 반영
        assertThat(countByUuid(normalShop.getShopUuid())).isEqualTo(1);
    }

    @Test
    void 같은_shop_uuid가_다른_ID로_있으면_새로_만들지_않고_충돌로_센다() {
        ShopModel shop = activeShop();
        Document misplaced = new Document("_id", 900_201L)
                .append("shop_uuid", shop.getShopUuid())
                .append("shop_name", "ID가 다른 예전 문서")
                .append("shop_status", "ACTIVE");
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(misplaced);

        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.IDENTITY_CONFLICT_SKIPPED);

        assertThat(findById(900_201L)).isEqualTo(misplaced);
        assertThat(findById(shop.getShopId())).isNull();
        assertThat(countByUuid(shop.getShopUuid())).isEqualTo(1);
    }

    @Test
    void 같은_ID인데_shop_uuid가_없는_문서도_덮어쓰지_않는다() {
        ShopModel shop = activeShop();
        Document unknown = new Document("_id", shop.getShopId()).append("shop_name", "출처 모를 문서");
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(unknown);

        assertThat(shopReadSyncService.syncShop(shop.getShopUuid())).isEqualTo(ShopReadSyncResult.IDENTITY_CONFLICT_SKIPPED);
        assertThat(findById(shop.getShopId())).isEqualTo(unknown);
    }

    @Test
    void 같은_ID와_같은_shop_uuid인_기존_문서는_충돌이_아니라_정상_갱신한다() {
        ShopModel shop = activeShop();
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(new Document("_id", shop.getShopId())
                .append("shop_uuid", shop.getShopUuid())
                .append("shop_name", "예전 이름")
                .append("product_count", 4L));

        ShopReadDbBackfillRunner.BackfillResult result = runner(false).backfill();

        assertThat(result.conflicted()).isZero();
        Document document = findById(shop.getShopId());
        assertThat(document.getString("shop_name")).isEqualTo(shop.getShopName());
        assertThat(document.getLong("product_count")).isEqualTo(4L);
        assertThat(document).doesNotContainKey("like_count");
    }

    private ShopReadDbBackfillRunner runner(boolean removeOrphans) {
        return new ShopReadDbBackfillRunner(shopRepository, shopListReadRepository, shopReadSyncService, 2, removeOrphans);
    }

    private ShopModel activeShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "백필" + suffix, "소개", "backfill-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        return shopRepository.findByShopUuid(shop.getShopUuid()).orElseThrow();
    }

    // MySQL에 없는 쇼핑몰 문서 (다른 환경에서 들어온 문서처럼 like_count까지 있음)
    private void insertForeignDocument(long shopId, String shopUuid) {
        mongoTemplate.getCollection(ShopListRead.COLLECTION).insertOne(new Document("_id", shopId)
                .append("shop_uuid", shopUuid)
                .append("shop_name", "다른 환경 문서")
                .append("shop_status", "ACTIVE")
                .append("product_count", 7L)
                .append("like_count", 3L)
                .append("sync_version", 1L));
    }

    private Document findById(long shopId) {
        return mongoTemplate.getCollection(ShopListRead.COLLECTION).find(new Document("_id", shopId)).first();
    }

    private long countByUuid(String shopUuid) {
        return mongoTemplate.getCollection(ShopListRead.COLLECTION).countDocuments(new Document("shop_uuid", shopUuid));
    }

    private long totalDocuments() {
        return mongoTemplate.getCollection(ShopListRead.COLLECTION).countDocuments();
    }
}
