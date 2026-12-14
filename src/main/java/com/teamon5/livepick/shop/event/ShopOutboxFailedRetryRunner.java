package com.teamon5.livepick.shop.event;

import com.teamon5.livepick.shop.model.ShopOutboxModel;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import com.teamon5.livepick.shop.repository.ShopOutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// FAILED Outbox 이벤트 재처리 (서버 시작 시 1회 실행)
// shop.outbox.failed-retry.enabled=true 일 때만 실행 (기본값 false) → 완료 후 다시 false로 돌려놓기
// - FAILED → PENDING (재시도 횟수 초기화). 실제 전송은 기존 Relay가 저장 순서대로 처리
// - 이벤트 ID·payload는 그대로 → 받는 쪽에서 같은 이벤트로 인식 (중복 처리 가능)
// - FAILED인 행만 바꾸는 조건부 UPDATE라 여러 번 또는 여러 서버에서 실행해도 한 번만 바뀜
// - 같은 쇼핑몰의 나중 이벤트가 이미 전송됐으면 순서가 뒤바뀌어 도착하므로 경고 로그를 남김
// shop.outbox.failed-retry.event-ids 를 지정하면 그 이벤트만, 비워두면 FAILED 전체를 재처리
@Slf4j
@Component
@ConditionalOnProperty(name = "shop.outbox.failed-retry.enabled", havingValue = "true")
public class ShopOutboxFailedRetryRunner implements ApplicationRunner {

    private static final int PAGE_SIZE = 100;

    private final ShopOutboxRepository shopOutboxRepository;
    private final Set<String> targetEventIds;

    public ShopOutboxFailedRetryRunner(
            ShopOutboxRepository shopOutboxRepository,
            @Value("${shop.outbox.failed-retry.event-ids:}") List<String> eventIds
    ) {
        this.shopOutboxRepository = shopOutboxRepository;
        this.targetEventIds = new LinkedHashSet<>();

        for (String eventId : eventIds) {
            if (eventId != null && !eventId.isBlank()) {
                targetEventIds.add(eventId.trim());
            }
        }
    }

    @Override
    public void run(ApplicationArguments args) {
        retry();
    }

    public RetryResult retry() {
        log.info("FAILED Outbox 이벤트 재처리 시작 (대상: {})",
                targetEventIds.isEmpty() ? "FAILED 전체" : "eventId " + targetEventIds.size() + "건");

        RetryResult result = targetEventIds.isEmpty() ? retryAllFailed() : retrySelected();

        log.info("FAILED Outbox 이벤트 재처리 완료: {}", result);
        return result;
    }

    private RetryResult retryAllFailed() {
        RetryCounter counter = new RetryCounter();
        long lastOutboxId = 0L;

        while (true) {
            List<ShopOutboxModel> page = shopOutboxRepository.findFailedAfter(lastOutboxId, PAGE_SIZE);

            if (page.isEmpty()) {
                break;
            }

            for (ShopOutboxModel outboxModel : page) {
                reset(outboxModel, counter);
            }

            lastOutboxId = page.get(page.size() - 1).getOutboxId();
        }

        return counter.toResult();
    }

    private RetryResult retrySelected() {
        RetryCounter counter = new RetryCounter();
        List<ShopOutboxModel> found = shopOutboxRepository.findByEventIds(targetEventIds);
        Set<String> foundEventIds = new LinkedHashSet<>();

        for (ShopOutboxModel outboxModel : found) {
            foundEventIds.add(outboxModel.getEventId());

            if (outboxModel.getOutboxStatus() != ShopOutboxStatus.FAILED) {
                log.warn("FAILED 상태가 아니라 재처리하지 않습니다. eventId={}, status={}",
                        outboxModel.getEventId(), outboxModel.getOutboxStatus());
                counter.skipped++;
                continue;
            }

            reset(outboxModel, counter);
        }

        for (String eventId : targetEventIds) {
            if (!foundEventIds.contains(eventId)) {
                log.warn("재처리할 이벤트를 찾지 못했습니다. eventId={}", eventId);
                counter.skipped++;
            }
        }

        return counter.toResult();
    }

    private void reset(ShopOutboxModel outboxModel, RetryCounter counter) {
        // 다른 서버가 먼저 바꿨으면 false → 건너뜀
        if (!shopOutboxRepository.resetFailedToPending(outboxModel.getOutboxId())) {
            counter.skipped++;
            return;
        }

        counter.reset++;

        if (shopOutboxRepository.existsNewerSent(outboxModel.getAggregateUuid(), outboxModel.getOutboxId())) {
            counter.orderWarnings++;
            log.warn("같은 쇼핑몰의 나중 이벤트가 이미 전송돼, 이 이벤트는 순서가 뒤바뀌어 도착합니다. "
                            + "받는 쪽은 eventId 중복과 순서 역전을 처리해야 합니다. eventId={}, eventType={}, aggregateUuid={}",
                    outboxModel.getEventId(), outboxModel.getEventType(), outboxModel.getAggregateUuid());
        }
    }

    // reset: PENDING으로 되돌린 수, skipped: 대상이 아니거나 이미 바뀐 수, orderWarnings: 순서가 뒤바뀌어 도착할 수
    public record RetryResult(int reset, int skipped, int orderWarnings) {
    }

    private static final class RetryCounter {
        private int reset;
        private int skipped;
        private int orderWarnings;

        private RetryResult toResult() {
            return new RetryResult(reset, skipped, orderWarnings);
        }
    }
}
