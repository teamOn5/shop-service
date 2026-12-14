package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopNotice;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShopNoticeJpaRepository extends JpaRepository<ShopNotice, Long> {

    Optional<ShopNotice> findByNoticeUuid(String noticeUuid);

    // 수정: 수정과 삭제가 동시에 들어와도 순서대로 처리되도록 공지 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from ShopNotice n where n.noticeUuid = :noticeUuid")
    Optional<ShopNotice> findByNoticeUuidForUpdate(@Param("noticeUuid") String noticeUuid);

    List<ShopNotice> findAllByShopIdAndDeletedAtIsNull(Long shopId, Pageable pageable);

    long countByShopIdAndDeletedAtIsNull(Long shopId);
}
