package com.teamon5.livepick.shop.model;

import com.msa.common.event.EventEnvelope;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;

// Transactional Outbox 이벤트
// 업무 데이터와 같은 트랜잭션에 저장하고, Relay가 Kafka로 보낸 뒤 SENT로 바꿈
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopOutboxModel {

    // 이 횟수만큼 실패하면 자동 재시도를 멈추고 FAILED로 둠
    public static final int MAX_ATTEMPTS = 10;

    private static final long BASE_BACKOFF_SECONDS = 1;
    private static final long MAX_BACKOFF_SECONDS = 300;
    private static final int MAX_ERROR_LENGTH = 500;

    private Long outboxId;
    private String eventId;
    private String aggregateType;
    private String aggregateUuid;
    private String eventType;
    private String payload;
    private Instant occurredAt;
    private ShopOutboxStatus outboxStatus;
    private int attemptCount;
    private LocalDateTime nextAttemptAt;
    private String lastError;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    // 발행할 이벤트를 Outbox에 쌓을 형태로 변환 (payload는 Envelope 전체 JSON)
    public static ShopOutboxModel pending(EventEnvelope<?> envelope, String envelopeJson) {
        return ShopOutboxModel.builder()
                .eventId(envelope.eventId())
                .aggregateType(envelope.aggregateType().name())
                .aggregateUuid(envelope.aggregateUuid())
                .eventType(envelope.eventType())
                .payload(envelopeJson)
                .occurredAt(envelope.occurredAt())
                .outboxStatus(ShopOutboxStatus.PENDING)
                .attemptCount(0)
                .build();
    }

    // 지금 보내도 되는지 (재시도 대기 시간이 지났는지)
    public boolean isReadyAt(LocalDateTime now) {
        return nextAttemptAt == null || !nextAttemptAt.isAfter(now);
    }

    // Kafka 전송 성공
    public void markSent(LocalDateTime now) {
        this.outboxStatus = ShopOutboxStatus.SENT;
        this.sentAt = now;
        this.nextAttemptAt = null;
        this.lastError = null;
    }

    // Kafka 전송 실패: 대기 시간을 1초부터 두 배씩 늘려(최대 5분) 다시 시도
    public void markSendFailed(String error, LocalDateTime now) {
        this.attemptCount++;
        this.lastError = truncate(error);

        if (attemptCount >= MAX_ATTEMPTS) {
            this.outboxStatus = ShopOutboxStatus.FAILED;
            this.nextAttemptAt = null;
            return;
        }

        long backoffSeconds = Math.min(BASE_BACKOFF_SECONDS << (attemptCount - 1), MAX_BACKOFF_SECONDS);
        this.nextAttemptAt = now.plusSeconds(backoffSeconds);
    }

    // 다시 보내도 실패하는 오류(메시지 크기 초과 등): 재시도하지 않고 바로 FAILED
    // FAILED는 Relay가 다시 보내지 않으므로 재처리하지 않으면 이 이벤트는 전달되지 않음
    public void markPermanentlyFailed(String error) {
        this.attemptCount++;
        this.lastError = truncate(error);
        this.outboxStatus = ShopOutboxStatus.FAILED;
        this.nextAttemptAt = null;
    }

    private static String truncate(String error) {
        if (error == null || error.length() <= MAX_ERROR_LENGTH) {
            return error;
        }

        return error.substring(0, MAX_ERROR_LENGTH);
    }
}
