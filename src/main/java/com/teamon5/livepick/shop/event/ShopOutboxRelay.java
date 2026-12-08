package com.teamon5.livepick.shop.event;

import com.msa.common.event.EventTopics;
import com.teamon5.livepick.shop.model.ShopOutboxModel;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import com.teamon5.livepick.shop.repository.ShopOutboxLockRepository;
import com.teamon5.livepick.shop.repository.ShopOutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Outbox에 쌓인 쇼핑몰 이벤트를 Kafka로 전송
// 1. 잠금 행을 잠가서 서버가 여러 대여도 한 번에 하나의 Relay만 전송 (중복 전송 방지)
// 2. 저장된 순서대로 보내고, 성공하면 같은 트랜잭션에서 SENT로 바꿈
// 3. 실패하면 재시도 시각을 뒤로 미루고 이번 실행은 멈춤 (같은 쇼핑몰의 뒤 이벤트가 먼저 나가지 않도록)
// 4. 다시 보내도 실패하는 오류(메시지 크기 초과 등)는 바로 FAILED로 두고 다음 이벤트를 계속 보냄
//    → 같은 쇼핑몰의 뒤 이벤트가 먼저 나가므로, FAILED 이벤트는 재처리(ShopOutboxFailedRetryRunner)하지 않으면 계속 빠진 상태로 남음
@Slf4j
@Component
public class ShopOutboxRelay {

    static final String RELAY_LOCK_NAME = "shop-outbox-relay";
    private static final int BATCH_SIZE = 100;

    private final ShopOutboxRepository shopOutboxRepository;
    private final ShopOutboxLockRepository shopOutboxLockRepository;
    private final ShopEventSender shopEventSender;
    private final TransactionTemplate transactionTemplate;

    private volatile boolean lockRowReady;

    public ShopOutboxRelay(
            ShopOutboxRepository shopOutboxRepository,
            ShopOutboxLockRepository shopOutboxLockRepository,
            ShopEventSender shopEventSender,
            PlatformTransactionManager transactionManager
    ) {
        this.shopOutboxRepository = shopOutboxRepository;
        this.shopOutboxLockRepository = shopOutboxLockRepository;
        this.shopEventSender = shopEventSender;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    // 보낸 이벤트 수를 반환
    public int relay() {
        return relay(LocalDateTime.now());
    }

    public int relay(LocalDateTime now) {
        // 잠금 행은 처음 한 번만 만듦 (잠금 트랜잭션 안에서 만들면 서로 기다리다 멈출 수 있어서 밖에서 처리)
        if (!lockRowReady) {
            shopOutboxLockRepository.createIfAbsent(RELAY_LOCK_NAME);
            lockRowReady = true;
        }

        // 보낼 이벤트가 없으면 잠그지 않고 끝냄
        if (!shopOutboxRepository.existsPending()) {
            return 0;
        }

        Integer sentCount = transactionTemplate.execute(status -> relayWithLock(now));

        return sentCount == null ? 0 : sentCount;
    }

    private int relayWithLock(LocalDateTime now) {
        // 잠금을 트랜잭션의 첫 작업으로 둠
        // 잠금을 얻은 뒤에 조회해야 앞선 Relay가 SENT로 바꾼 결과를 보고 같은 이벤트를 다시 보내지 않음
        shopOutboxLockRepository.lock(RELAY_LOCK_NAME);

        List<ShopOutboxModel> pendingEvents = shopOutboxRepository.findPending(BATCH_SIZE);

        // 재시도 대기 중인 이벤트가 있는 쇼핑몰은 뒤 이벤트도 보내지 않음 (순서 유지)
        Set<String> waitingAggregates = new HashSet<>();
        int sentCount = 0;

        for (ShopOutboxModel outboxModel : pendingEvents) {
            String aggregateUuid = outboxModel.getAggregateUuid();

            if (waitingAggregates.contains(aggregateUuid)) {
                continue;
            }

            if (!outboxModel.isReadyAt(now)) {
                waitingAggregates.add(aggregateUuid);
                continue;
            }

            try {
                shopEventSender.send(EventTopics.SHOP_EVENTS, aggregateUuid, outboxModel.getPayload());
            } catch (RuntimeException exception) {
                if (exception instanceof ShopEventSendException sendException && !sendException.isRetriable()) {
                    // 메시지 자체 문제라 재시도해도 실패하고 브로커 장애도 아니므로 이번 실행을 멈추지 않음
                    outboxModel.markPermanentlyFailed(errorMessage(exception));
                    shopOutboxRepository.save(outboxModel);
                    log.error("Outbox 이벤트를 다시 보내도 실패하는 오류라 바로 FAILED로 바꿉니다. 재처리하지 않으면 이 이벤트는 전달되지 않습니다. "
                                    + "eventId={}, eventType={}, aggregateUuid={}",
                            outboxModel.getEventId(), outboxModel.getEventType(), outboxModel.getAggregateUuid(), exception);
                    continue;
                }

                // 다시 보내면 성공할 수 있는 오류: 기존 정책대로 재시도 시각을 미룸 (10번 실패하면 FAILED)
                outboxModel.markSendFailed(errorMessage(exception), now);
                shopOutboxRepository.save(outboxModel);
                logFailure(outboxModel, exception);

                // 브로커 장애일 가능성이 높으므로 이번 실행은 여기서 멈추고 다음 실행에서 재시도
                break;
            }

            outboxModel.markSent(now);
            shopOutboxRepository.save(outboxModel);
            sentCount++;
        }

        return sentCount;
    }

    private void logFailure(ShopOutboxModel outboxModel, RuntimeException exception) {
        if (outboxModel.getOutboxStatus() == ShopOutboxStatus.FAILED) {
            log.error("Outbox 이벤트 전송을 {}회 실패해 자동 재시도를 중단합니다. eventId={}, eventType={}, aggregateUuid={}",
                    outboxModel.getAttemptCount(), outboxModel.getEventId(), outboxModel.getEventType(),
                    outboxModel.getAggregateUuid(), exception);
            return;
        }

        log.warn("Outbox 이벤트 전송 실패, {}에 재시도합니다. eventId={}, attempt={}, error={}",
                outboxModel.getNextAttemptAt(), outboxModel.getEventId(), outboxModel.getAttemptCount(),
                outboxModel.getLastError());
    }

    private static String errorMessage(Throwable exception) {
        String message = exception.getClass().getSimpleName() + ": " + exception.getMessage();
        Throwable cause = exception.getCause();

        if (cause != null) {
            message += " (cause: " + cause.getClass().getSimpleName() + ": " + cause.getMessage() + ")";
        }

        return message;
    }
}
