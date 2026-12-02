package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCoupon;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShopCouponJpaRepository extends JpaRepository<ShopCoupon, Long> {

    Optional<ShopCoupon> findByCouponUuid(String couponUuid);

    // 수정: 수정과 비활성화가 동시에 들어와도 서로 덮어쓰지 않도록 쿠폰 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ShopCoupon c where c.couponUuid = :couponUuid")
    Optional<ShopCoupon> findByCouponUuidForUpdate(@Param("couponUuid") String couponUuid);

    List<ShopCoupon> findAllByShopId(Long shopId, Pageable pageable);

    long countByShopId(Long shopId);

    // 활성 상태이고, 발급 기간 안이며, 남은 수량이 있는 쿠폰 조회 (마감이 가까운 순)
    @Query("""
            select c from ShopCoupon c
            where c.shopId = :shopId
              and c.isActive = true
              and c.startAt <= :now
              and c.endAt >= :now
              and (c.totalQuantity is null or c.issuedQuantity < c.totalQuantity)
            order by c.endAt asc, c.couponId desc
            """)
    List<ShopCoupon> findIssuableByShopId(
            @Param("shopId") Long shopId,
            @Param("now") LocalDateTime now
    );

    // 수정: 발급 가능한 쿠폰을 모두 불러오지 않고 개수만 조회 (조건은 findIssuableByShopId와 동일)
    @Query("""
            select count(c) from ShopCoupon c
            where c.shopId = :shopId
              and c.isActive = true
              and c.startAt <= :now
              and c.endAt >= :now
              and (c.totalQuantity is null or c.issuedQuantity < c.totalQuantity)
            """)
    long countIssuableByShopId(
            @Param("shopId") Long shopId,
            @Param("now") LocalDateTime now
    );
}