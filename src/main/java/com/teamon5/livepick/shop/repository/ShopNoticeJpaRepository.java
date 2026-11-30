package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopNotice;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopNoticeJpaRepository extends JpaRepository<ShopNotice, Long> {

    Optional<ShopNotice> findByNoticeUuid(String noticeUuid);

    List<ShopNotice> findAllByShopIdAndDeletedAtIsNull(Long shopId, Pageable pageable);

    long countByShopIdAndDeletedAtIsNull(Long shopId);
}
