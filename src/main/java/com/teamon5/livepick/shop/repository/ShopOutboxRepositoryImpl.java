package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutbox;
import com.teamon5.livepick.shop.model.ShopOutboxModel;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ShopOutboxRepositoryImpl implements ShopOutboxRepository {

    private final ShopOutboxJpaRepository shopOutboxJpaRepository;

    // 이벤트 저장
    @Override
    public ShopOutboxModel save(ShopOutboxModel outboxModel) {
        return shopOutboxJpaRepository.saveAndFlush(ShopOutbox.from(outboxModel)).toModel();
    }

    // 보내지 않은 이벤트를 저장 순서대로 조회
    @Override
    public List<ShopOutboxModel> findPending(int limit) {
        return shopOutboxJpaRepository
                .findByOutboxStatusOrderByOutboxIdAsc(ShopOutboxStatus.PENDING, PageRequest.of(0, limit))
                .stream()
                .map(ShopOutbox::toModel)
                .toList();
    }

    // 보내지 않은 이벤트가 있는지
    @Override
    public boolean existsPending() {
        return shopOutboxJpaRepository.existsByOutboxStatus(ShopOutboxStatus.PENDING);
    }

    // 쇼핑몰의 가장 최근 이벤트 번호
    @Override
    public long findLatestOutboxId(String aggregateUuid) {
        Long latestOutboxId = shopOutboxJpaRepository.findMaxOutboxIdByAggregateUuid(aggregateUuid);

        return latestOutboxId == null ? 0L : latestOutboxId;
    }

    // 정리할 SENT 이벤트 번호
    @Override
    public List<Long> findCleanupTargetIds(LocalDateTime sentBefore, int limit) {
        return shopOutboxJpaRepository.findCleanupTargetIds(ShopOutboxStatus.SENT, sentBefore, PageRequest.of(0, limit));
    }

    // SENT 이벤트 삭제
    @Override
    public int deleteSent(Collection<Long> outboxIds) {
        if (outboxIds.isEmpty()) {
            return 0;
        }

        return shopOutboxJpaRepository.deleteByOutboxIdInAndOutboxStatus(outboxIds, ShopOutboxStatus.SENT);
    }

    // FAILED 이벤트 조회
    @Override
    public List<ShopOutboxModel> findFailedAfter(long lastOutboxId, int limit) {
        return shopOutboxJpaRepository
                .findByOutboxStatusAndOutboxIdGreaterThanOrderByOutboxIdAsc(
                        ShopOutboxStatus.FAILED, lastOutboxId, PageRequest.of(0, limit))
                .stream()
                .map(ShopOutbox::toModel)
                .toList();
    }

    // 이벤트 ID로 조회
    @Override
    public List<ShopOutboxModel> findByEventIds(Collection<String> eventIds) {
        if (eventIds.isEmpty()) {
            return List.of();
        }

        return shopOutboxJpaRepository.findByEventIdInOrderByOutboxIdAsc(eventIds)
                .stream()
                .map(ShopOutbox::toModel)
                .toList();
    }

    // FAILED → PENDING
    @Override
    public boolean resetFailedToPending(long outboxId) {
        return shopOutboxJpaRepository.resetToPending(outboxId, ShopOutboxStatus.FAILED, ShopOutboxStatus.PENDING) > 0;
    }

    // 같은 쇼핑몰의 나중 이벤트가 이미 전송됐는지
    @Override
    public boolean existsNewerSent(String aggregateUuid, long outboxId) {
        return shopOutboxJpaRepository.existsByAggregateUuidAndOutboxStatusAndOutboxIdGreaterThan(
                aggregateUuid, ShopOutboxStatus.SENT, outboxId);
    }
}
