package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.Shop;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShopJpaRepository extends JpaRepository<Shop, Long> {

    // Read DB 백필용: 쇼핑몰 ID 순서로 lastShopId 다음 행부터 조회 (페이지 단위)
    List<Shop> findByShopIdGreaterThanOrderByShopIdAsc(Long lastShopId, Pageable pageable);

    Optional<Shop> findByShopUuid(String shopUuid);

    // 수정: 동시에 수정해도 서로의 변경을 덮어쓰지 않도록 쇼핑몰 UUID로 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shop s where s.shopUuid = :shopUuid")
    Optional<Shop> findByShopUuidForUpdate(@Param("shopUuid") String shopUuid);

    // 수정: 같은 쇼핑몰에 대한 작업을 한 번에 하나씩 처리하도록 쇼핑몰 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shop s where s.shopId = :shopId")
    Optional<Shop> findByShopIdForUpdate(@Param("shopId") Long shopId);

    // 추가: 쇼핑몰 URL 사용 여부 (삭제된 쇼핑몰 제외)
    boolean existsByShopUrlAndDeletedAtIsNull(String shopUrl);

    // 추가: 같은 URL로 동시에 개설 신청해도 순서대로 확인하도록 같은 URL의 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shop s where s.shopUrl = :shopUrl and s.deletedAt is null")
    List<Shop> findAllByShopUrlForUpdate(@Param("shopUrl") String shopUrl);
}
