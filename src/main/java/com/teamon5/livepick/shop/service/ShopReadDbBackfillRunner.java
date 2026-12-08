package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

// 기존 쇼핑몰을 MongoDB Read DB에 한 번에 채우는 백필 (서버 시작 시 1회 실행)
// shop.read-db.backfill.enabled=true 일 때만 실행 (기본값 false) → 완료 후 다시 false로 돌려놓기
// 쇼핑몰 ID 순서로 페이지 단위로 읽고, 쇼핑몰마다 이벤트 수신과 같은 동기화 로직을 사용
// → 다시 실행해도 shop-service 소유 필드만 갱신되고 다른 서비스 소유 필드는 바뀌지 않음
@Slf4j
@Component
@ConditionalOnProperty(name = "shop.read-db.backfill.enabled", havingValue = "true")
public class ShopReadDbBackfillRunner implements ApplicationRunner {

    private final ShopRepository shopRepository;
    private final ShopReadSyncService shopReadSyncService;
    private final int pageSize;

    public ShopReadDbBackfillRunner(
            ShopRepository shopRepository,
            ShopReadSyncService shopReadSyncService,
            @Value("${shop.read-db.backfill.page-size:100}") int pageSize
    ) {
        this.shopRepository = shopRepository;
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

        BackfillResult result = new BackfillResult(pages, synced, skipped, failed);
        log.info("Read DB 백필 완료: {} - 완료 후 shop.read-db.backfill.enabled 를 false로 되돌려 주세요.", result);

        return result;
    }

    public record BackfillResult(int pages, int synced, int skipped, int failed) {
    }
}
