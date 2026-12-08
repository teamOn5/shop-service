package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopOutboxModel;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDateTime;

// 쇼핑몰 이벤트 Outbox (업무 데이터와 같은 트랜잭션에 저장 → Relay가 Kafka로 전송)
// event_id UNIQUE: 같은 이벤트가 두 번 쌓이지 않도록 막음
@Entity
@Table(
        name = "shop_outbox",
        uniqueConstraints = @UniqueConstraint(name = "uk_shop_outbox_event_id", columnNames = "event_id"),
        indexes = {
                @Index(name = "idx_shop_outbox_status_outbox_id", columnList = "outbox_status, outbox_id"),
                // Read DB 동기화 버전(쇼핑몰별 최신 outbox_id) 조회용
                @Index(name = "idx_shop_outbox_aggregate_uuid_outbox_id", columnList = "aggregate_uuid, outbox_id"),
                // 오래된 SENT 이벤트 정리용
                @Index(name = "idx_shop_outbox_status_sent_at", columnList = "outbox_status, sent_at")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "outbox_id", nullable = false)
    private Long outboxId;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(name = "aggregate_type", nullable = false, length = 30)
    private String aggregateType;

    @Column(name = "aggregate_uuid", nullable = false, length = 36)
    private String aggregateUuid;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    // Envelope 전체 JSON (Relay가 그대로 전송)
    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "outbox_status", nullable = false, length = 30)
    private ShopOutboxStatus outboxStatus;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private ShopOutbox(
            Long outboxId,
            String eventId,
            String aggregateType,
            String aggregateUuid,
            String eventType,
            String payload,
            Instant occurredAt,
            ShopOutboxStatus outboxStatus,
            int attemptCount,
            LocalDateTime nextAttemptAt,
            String lastError,
            LocalDateTime sentAt,
            LocalDateTime createdAt
    ) {
        this.outboxId = outboxId;
        this.eventId = eventId;
        this.aggregateType = aggregateType;
        this.aggregateUuid = aggregateUuid;
        this.eventType = eventType;
        this.payload = payload;
        this.occurredAt = occurredAt;
        this.outboxStatus = outboxStatus;
        this.attemptCount = attemptCount;
        this.nextAttemptAt = nextAttemptAt;
        this.lastError = lastError;
        this.sentAt = sentAt;
        this.createdAt = createdAt;
    }

    // Model을 Entity로 변환
    public static ShopOutbox from(ShopOutboxModel outboxModel) {
        return ShopOutbox.builder()
                .outboxId(outboxModel.getOutboxId())
                .eventId(outboxModel.getEventId())
                .aggregateType(outboxModel.getAggregateType())
                .aggregateUuid(outboxModel.getAggregateUuid())
                .eventType(outboxModel.getEventType())
                .payload(outboxModel.getPayload())
                .occurredAt(outboxModel.getOccurredAt())
                .outboxStatus(outboxModel.getOutboxStatus())
                .attemptCount(outboxModel.getAttemptCount())
                .nextAttemptAt(outboxModel.getNextAttemptAt())
                .lastError(outboxModel.getLastError())
                .sentAt(outboxModel.getSentAt())
                .createdAt(outboxModel.getCreatedAt())
                .build();
    }

    // Entity를 Model로 변환
    public ShopOutboxModel toModel() {
        return ShopOutboxModel.builder()
                .outboxId(outboxId)
                .eventId(eventId)
                .aggregateType(aggregateType)
                .aggregateUuid(aggregateUuid)
                .eventType(eventType)
                .payload(payload)
                .occurredAt(occurredAt)
                .outboxStatus(outboxStatus)
                .attemptCount(attemptCount)
                .nextAttemptAt(nextAttemptAt)
                .lastError(lastError)
                .sentAt(sentAt)
                .createdAt(createdAt)
                .build();
    }
}
