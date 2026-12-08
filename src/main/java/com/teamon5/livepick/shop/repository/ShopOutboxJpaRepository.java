package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutbox;
import com.teamon5.livepick.shop.model.ShopOutboxStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShopOutboxJpaRepository extends JpaRepository<ShopOutbox, Long> {

    // 저장된 순서(outbox_id)대로 조회해야 같은 쇼핑몰 이벤트의 순서가 유지됨
    List<ShopOutbox> findByOutboxStatusOrderByOutboxIdAsc(ShopOutboxStatus outboxStatus, Pageable pageable);

    boolean existsByOutboxStatus(ShopOutboxStatus outboxStatus);
}
