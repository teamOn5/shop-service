package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadKey;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.extern.slf4j.Slf4j;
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

    public ShopReadDbBackfillRunner(
            ShopRepository shopRepository,
            ShopListReadRepository shopListReadRepository,
            ShopReadSyncService shopReadSyncService,
            @Value("${shop.read-db.backfill.page-size:100}") int pageSize
    ) {
        this.shopRepository = shopRepository;
        this.shopListReadRepository = shopListReadRepository;
        this.shopReadSyncService = shopReadSyncService;
        this.pageSize = Math.max(pageSize, 1);
    }

    @Override
    public void run(ApplicationArguments args) {
        backfill();
    }

    public BackfillResult backfill() {
        log.info("Read DB 백필 시작 (pageSize={})", pageSize);

        long lastShopId = 0L;
        int pages = 0;
        int synced = 0;
        int skipped = 0;
        int failed = 0;

        while (true) {
            List<ShopModel> page = shopRepository.findNextPage(lastShopId, pageSize);

            if (page.isEmpty()) {
                break;
            }

            pages++;

            for (ShopModel shopModel : page) {
                try {
                    if (shopReadSyncService.syncShop(shopModel.getShopUuid()) == ShopReadSyncResult.SYNCED) {
                        synced++;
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

        int removed = removeOrphanDocuments();

        BackfillResult result = new BackfillResult(pages, synced, skipped, failed, removed);
        log.info("Read DB 백필 완료: {} - 완료 후 shop.read-db.backfill.enabled 를 false로 되돌려 주세요.", result);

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

    public record BackfillResult(int pages, int synced, int skipped, int failed, int removed) {
    }
}
