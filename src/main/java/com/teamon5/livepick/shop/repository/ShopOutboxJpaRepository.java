package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutbox;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ShopOutboxJpaRepository extends JpaRepository<ShopOutbox, Long> {

    // 저장된 순서(outbox_id)대로 조회해야 같은 쇼핑몰 이벤트의 순서가 유지됨
    List<ShopOutbox> findByOutboxStatusOrderByOutboxIdAsc(ShopOutboxStatus outboxStatus, Pageable pageable);

    boolean existsByOutboxStatus(ShopOutboxStatus outboxStatus);

    // 쇼핑몰(aggregate)의 가장 최근 이벤트 번호 (이벤트가 없으면 null)
    @Query("select max(o.outboxId) from ShopOutbox o where o.aggregateUuid = :aggregateUuid")
    Long findMaxOutboxIdByAggregateUuid(@Param("aggregateUuid") String aggregateUuid);

    // 정리 대상: sentBefore 이전에 보낸 SENT 이벤트 중 쇼핑몰별 가장 최근 행(최대 outbox_id)을 뺀 것
    // 최근 행은 Read DB 동기화 버전이라 남겨야 함 (상태와 관계없이 최대 outbox_id는 삭제하지 않음)
    @Query("""
            select o.outboxId from ShopOutbox o
            where o.outboxStatus = :status
              and o.sentAt < :sentBefore
              and o.outboxId < (select max(latest.outboxId) from ShopOutbox latest
                                where latest.aggregateUuid = o.aggregateUuid)
            order by o.outboxId asc
            """)
    List<Long> findCleanupTargetIds(
            @Param("status") ShopOutboxStatus status,
            @Param("sentBefore") LocalDateTime sentBefore,
            Pageable pageable
    );

    // 지정한 행 중 상태가 맞는 행만 삭제 (조회 뒤 상태가 바뀐 행은 지우지 않음)
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("delete from ShopOutbox o where o.outboxId in :outboxIds and o.outboxStatus = :status")
    int deleteByOutboxIdInAndOutboxStatus(
            @Param("outboxIds") Collection<Long> outboxIds,
            @Param("status") ShopOutboxStatus status
    );

    List<ShopOutbox> findByOutboxStatusAndOutboxIdGreaterThanOrderByOutboxIdAsc(
            ShopOutboxStatus outboxStatus, Long outboxId, Pageable pageable);

    List<ShopOutbox> findByEventIdInOrderByOutboxIdAsc(Collection<String> eventIds);

    // FAILED인 행만 PENDING으로 되돌림 (조건부 UPDATE라 여러 서버가 동시에 실행해도 한 번만 바뀜)
    // event_id와 payload는 그대로 두어 같은 이벤트 ID로 다시 전송됨
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
            update ShopOutbox o
            set o.outboxStatus = :pending, o.attemptCount = 0, o.nextAttemptAt = null
            where o.outboxId = :outboxId and o.outboxStatus = :failed
            """)
    int resetToPending(
            @Param("outboxId") Long outboxId,
            @Param("failed") ShopOutboxStatus failed,
            @Param("pending") ShopOutboxStatus pending
    );

    boolean existsByAggregateUuidAndOutboxStatusAndOutboxIdGreaterThan(
            String aggregateUuid, ShopOutboxStatus outboxStatus, Long outboxId);
}
