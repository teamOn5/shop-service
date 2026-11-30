package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.Shop;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShopJpaRepository extends JpaRepository<Shop, Long> {

    Optional<Shop> findByShopUuid(String shopUuid);

    // 수정: 동시에 수정해도 서로의 변경을 덮어쓰지 않도록 쇼핑몰 UUID로 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shop s where s.shopUuid = :shopUuid")
    Optional<Shop> findByShopUuidForUpdate(@Param("shopUuid") String shopUuid);

    // 수정: 같은 쇼핑몰에 대한 작업을 한 번에 하나씩 처리하도록 쇼핑몰 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shop s where s.shopId = :shopId")
    Optional<Shop> findByShopIdForUpdate(@Param("shopId") Long shopId);
}
