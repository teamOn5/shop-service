package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutbox;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShopOutboxJpaRepository extends JpaRepository<ShopOutbox, Long> {

    // 저장된 순서(outbox_id)대로 조회해야 같은 쇼핑몰 이벤트의 순서가 유지됨
    List<ShopOutbox> findByOutboxStatusOrderByOutboxIdAsc(ShopOutboxStatus outboxStatus, Pageable pageable);

    boolean existsByOutboxStatus(ShopOutboxStatus outboxStatus);

    // 쇼핑몰(aggregate)의 가장 최근 이벤트 번호 (이벤트가 없으면 null)
    @Query("select max(o.outboxId) from ShopOutbox o where o.aggregateUuid = :aggregateUuid")
    Long findMaxOutboxIdByAggregateUuid(@Param("aggregateUuid") String aggregateUuid);
}
