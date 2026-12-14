package com.teamon5.livepick.shop.event;

import com.teamon5.livepick.shop.service.ShopReadSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

// 추가: Kafka 재시도까지 모두 실패한 쇼핑몰을 주기적으로 다시 동기화 (기본 5분마다)
// MySQL·Mongo 장애가 풀리면 다음 실행에서 자동으로 맞춰짐, 다시 실패하면 대기열에 남겨 다음 실행에서 재시도
// shop.read-db.sync.retry.enabled=false 로 끌 수 있음 (기본값: 켜짐)
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "shop.read-db.sync.retry.enabled", havingValue = "true", matchIfMissing = true)
public class ShopReadSyncRetryScheduler {

    private final ShopReadSyncRetryQueue shopReadSyncRetryQueue;
    private final ShopReadSyncService shopReadSyncService;

    @Scheduled(fixedDelayString = "${shop.read-db.sync.retry.fixed-delay-ms:300000}")
    public void retryFailedSyncs() {
        retry();
    }

    // 다시 동기화에 성공한 쇼핑몰 수
    public int retry() {
        List<String> shopUuids = shopReadSyncRetryQueue.drain();

        if (shopUuids.isEmpty()) {
            return 0;
        }

        int succeeded = 0;

        for (String shopUuid : shopUuids) {
            try {
                shopReadSyncService.syncShop(shopUuid);
                succeeded++;
            } catch (RuntimeException exception) {
                shopReadSyncRetryQueue.add(shopUuid);
                log.warn("Read DB 재처리 실패, 다음 실행에서 다시 시도합니다. shopUuid={}, error={}",
                        shopUuid, exception.toString());
            }
        }

        log.info("Read DB 재처리: {}건 중 {}건 성공, 남은 대기 {}건", shopUuids.size(), succeeded, shopReadSyncRetryQueue.size());

        return succeeded;
    }
}
