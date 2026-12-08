package com.teamon5.livepick.shop.event;

import com.teamon5.livepick.shop.repository.ShopOutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

// 오래된 SENT Outbox 이벤트 정리 (기본: 매일 04:00, 7일 지난 이벤트)
// - 쇼핑몰별 가장 최근 행은 남김 → Read DB 동기화 버전(쇼핑몰별 최대 outbox_id)이 작아지지 않음
// - PENDING·FAILED는 지우지 않음
// - 한 번에 batch-size개씩 나눠 지움 (배치마다 짧은 트랜잭션)
// - 여러 서버에서 동시에 실행돼도 이미 지운 행은 무시되므로 안전
// shop.outbox.cleanup.enabled=false 로 끌 수 있음 (기본값: 켜짐)
@Slf4j
@Component
@ConditionalOnProperty(name = "shop.outbox.cleanup.enabled", havingValue = "true", matchIfMissing = true)
public class ShopOutboxCleanupScheduler {

    private final ShopOutboxRepository shopOutboxRepository;
    private final int retentionDays;
    private final int batchSize;

    public ShopOutboxCleanupScheduler(
            ShopOutboxRepository shopOutboxRepository,
            @Value("${shop.outbox.cleanup.retention-days:7}") int retentionDays,
            @Value("${shop.outbox.cleanup.batch-size:500}") int batchSize
    ) {
        if (retentionDays < 1) {
            throw new IllegalArgumentException("shop.outbox.cleanup.retention-days는 1 이상이어야 합니다. (현재 " + retentionDays + ")");
        }

        this.shopOutboxRepository = shopOutboxRepository;
        this.retentionDays = retentionDays;
        this.batchSize = Math.max(batchSize, 1);
    }

    @Scheduled(cron = "${shop.outbox.cleanup.cron:0 0 4 * * *}")
    public void scheduledCleanup() {
        try {
            int deleted = cleanup(LocalDateTime.now());
            log.info("Outbox SENT 이벤트 정리 완료: {}건 삭제 (보관 기간 {}일)", deleted, retentionDays);
        } catch (RuntimeException exception) {
            // 다음 주기에 다시 정리하면 되므로 서버에는 영향 없음
            log.error("Outbox SENT 이벤트 정리 실패", exception);
        }
    }

    // 삭제한 개수를 반환
    public int cleanup(LocalDateTime now) {
        LocalDateTime sentBefore = now.minusDays(retentionDays);
        int deletedTotal = 0;

        while (true) {
            List<Long> targetIds = shopOutboxRepository.findCleanupTargetIds(sentBefore, batchSize);

            if (targetIds.isEmpty()) {
                break;
            }

            int deleted = shopOutboxRepository.deleteSent(targetIds);
            deletedTotal += deleted;

            // 마지막 배치이거나, 다른 서버가 먼저 지워서 지운 행이 없으면 끝냄
            if (targetIds.size() < batchSize || deleted == 0) {
                break;
            }
        }

        return deletedTotal;
    }
}
