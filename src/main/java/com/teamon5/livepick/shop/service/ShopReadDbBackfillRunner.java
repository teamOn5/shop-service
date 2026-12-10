package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadKey;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// 기존 쇼핑몰을 MongoDB Read DB에 한 번에 채우는 백필 (서버 시작 시 1회 실행)
// shop.read-db.backfill.enabled=true 일 때만 실행 (기본값 false) → 완료 후 다시 false로 돌려놓기
// 쇼핑몰 ID 순서로 페이지 단위로 읽고, 쇼핑몰마다 이벤트 수신과 같은 동기화 로직을 사용
// → 다시 실행해도 shop-service 소유 필드만 갱신되고 다른 서비스 소유 필드는 바뀌지 않음
// 추가: 2단계로 Read DB(shop_reads)를 훑어 MySQL에 없거나 삭제된 쇼핑몰의 문서(고아 문서)를 제거
//       → MySQL 쪽만 훑으면 MySQL에서 사라진 쇼핑몰은 다시 볼 일이 없어 문서가 계속 남았음
//       → 예전 컬렉션(shop_list_read)은 읽지도 지우지도 않음
@Slf4j
@Component
@ConditionalOnProperty(name = "shop.read-db.backfill.enabled", havingValue = "true")
public class ShopReadDbBackfillRunner implements ApplicationRunner {

    private final ShopRepository shopRepository;
    private final ShopListReadRepository shopListReadRepository;
    private final ShopReadSyncService shopReadSyncService;
    private final int pageSize;
    // [추가 2026-12-10] 2단계(고아 문서 제거) 실행 여부. 기본값 true = 기존 동작 그대로
    // false면 1단계(MySQL → Read DB 채우기)만 하고 Read DB 문서는 하나도 지우지 않음 (DEV 첫 백필용)
    // 백필 실행 여부(shop.read-db.backfill.enabled)와는 서로 독립된 설정
    private final boolean removeOrphans;

    // [추가 2026-12-10] 기존 생성자 호출(테스트 등)은 그대로 동작하도록 유지 → 고아 문서 제거는 기존처럼 켜짐
    public ShopReadDbBackfillRunner(
            ShopRepository shopRepository,
            ShopListReadRepository shopListReadRepository,
            ShopReadSyncService shopReadSyncService,
            int pageSize
    ) {
        this(shopRepository, shopListReadRepository, shopReadSyncService, pageSize, true);
    }

    // [수정 2026-12-10] removeOrphans 설정을 받는 생성자를 Spring이 사용 (기존 4개 인자 + 새 설정 1개)
    @Autowired
    public ShopReadDbBackfillRunner(
            ShopRepository shopRepository,
            ShopListReadRepository shopListReadRepository,
            ShopReadSyncService shopReadSyncService,
            @Value("${shop.read-db.backfill.page-size:100}") int pageSize,
            @Value("${shop.read-db.backfill.remove-orphans:true}") boolean removeOrphans
    ) {
        this.shopRepository = shopRepository;
        this.shopListReadRepository = shopListReadRepository;
        this.shopReadSyncService = shopReadSyncService;
        this.pageSize = Math.max(pageSize, 1);
        this.removeOrphans = removeOrphans;
    }

    @Override
    public void run(ApplicationArguments args) {
        backfill();
    }

    public BackfillResult backfill() {
        log.info("Read DB 백필 시작 (pageSize={}, removeOrphans={})", pageSize, removeOrphans);

        long lastShopId = 0L;
        int pages = 0;
        int synced = 0;
        int skipped = 0;
        int failed = 0;
        int conflicted = 0;

        while (true) {
            List<ShopModel> page = shopRepository.findNextPage(lastShopId, pageSize);

            if (page.isEmpty()) {
                break;
            }

            pages++;

            for (ShopModel shopModel : page) {
                try {
                    // [수정 2026-12-10] 기존: SYNCED면 synced, 나머지는 모두 skipped
                    // 변경: 식별자 충돌(다른 쇼핑몰 문서)은 conflicted로 따로 셈 → 로그에서 일반 건너뛰기와 구분
                    ShopReadSyncResult syncResult = shopReadSyncService.syncShop(shopModel.getShopUuid());
                    if (syncResult == ShopReadSyncResult.SYNCED) {
                        synced++;
                    } else if (syncResult == ShopReadSyncResult.IDENTITY_CONFLICT_SKIPPED) {
                        conflicted++;
                    } else {
                        skipped++;
                    }
                } catch (RuntimeException exception) {
                    // 한 쇼핑몰이 실패해도 나머지는 계속 진행
                    failed++;
                    log.error("Read DB 백필 실패: shopUuid={}", shopModel.getShopUuid(), exception);
                }
            }

            lastShopId = page.get(page.size() - 1).getShopId();

            if (page.size() < pageSize) {
                break;
            }
        }

        // [수정 2026-12-10] 기존: int removed = removeOrphanDocuments();
        // 변경: removeOrphans=false면 2단계를 건너뛰어 기존 Read DB 문서를 지우지 않음
        int removed = 0;
        if (removeOrphans) {
            removed = removeOrphanDocuments();
        } else {
            log.info("Read DB 백필: 고아 문서 제거를 건너뜁니다 (shop.read-db.backfill.remove-orphans=false). 기존 문서는 삭제하지 않습니다.");
        }

        BackfillResult result = new BackfillResult(pages, synced, skipped, failed, removed, conflicted);
        log.info("Read DB 백필 완료: {} - 완료 후 shop.read-db.backfill.enabled 를 false로 되돌려 주세요.", result);
        // [추가 2026-12-10] 충돌이 있으면 따로 경고 (어떤 쇼핑몰인지는 위의 'Read DB 동기화: ... 식별자가 충돌' 로그에 있음)
        if (conflicted > 0) {
            log.warn("Read DB 백필: 다른 쇼핑몰 문서와 식별자가 충돌해 갱신하지 않은 쇼핑몰 {}개. 기존 문서를 확인해 주세요.", conflicted);
        }

        return result;
    }

    // 추가: Read DB 문서 중 MySQL에 없거나 삭제된 쇼핑몰 문서 제거
    // 판단과 제거는 이벤트 수신과 같은 syncShop을 그대로 써서 버전 비교 규칙을 공유함 (동시에 실행돼도 최신 값 보호)
    private int removeOrphanDocuments() {
        long lastShopId = 0L;
        int removed = 0;

        while (true) {
            List<ShopReadKey> keys = shopListReadRepository.findNextKeys(lastShopId, pageSize);

            if (keys.isEmpty()) {
                break;
            }

            Map<Long, ShopModel> shopsById = shopRepository.findAllByShopIds(keys.stream().map(ShopReadKey::shopId).toList())
                    .stream()
                    .collect(Collectors.toMap(ShopModel::getShopId, Function.identity()));

            for (ShopReadKey key : keys) {
                ShopModel shopModel = shopsById.get(key.shopId());

                if (shopModel != null && !shopModel.isDeleted()) {
                    continue;
                }

                if (key.shopUuid() == null) {
                    log.warn("Read DB 백필: shop_uuid가 없는 문서라 자동 정리하지 않습니다. shopId={}", key.shopId());
                    continue;
                }

                try {
                    if (shopReadSyncService.syncShop(key.shopUuid()) == ShopReadSyncResult.REMOVED) {
                        removed++;
                    }
                } catch (RuntimeException exception) {
                    log.error("Read DB 백필: 고아 문서 정리 실패 shopUuid={}", key.shopUuid(), exception);
                }
            }

            lastShopId = keys.get(keys.size() - 1).shopId();

            if (keys.size() < pageSize) {
                break;
            }
        }

        return removed;
    }

    // [수정 2026-12-10] conflicted 추가: 식별자 충돌로 갱신하지 않은 쇼핑몰 수 (skipped·failed와 별도)
    public record BackfillResult(int pages, int synced, int skipped, int failed, int removed, int conflicted) {
    }
}
