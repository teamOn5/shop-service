package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopAdmin;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShopAdminJpaRepository extends JpaRepository<ShopAdmin, Long> {

    // 같은 사용자의 행이 여러 개여도 가장 최근 행 하나만 조회
    Optional<ShopAdmin> findFirstByShopIdAndUserUuidAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdDesc(
            Long shopId,
            String userUuid,
            ShopAdminStatus adminStatus
    );

    // 추가: 쇼핑몰의 활동 중인 구성원 목록 (참여 순서대로)
    List<ShopAdmin> findAllByShopIdAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdAsc(
            Long shopId,
            ShopAdminStatus adminStatus
    );

    // 추가: 사용자가 활동 중인 쇼핑몰 관리자 행 목록 (참여 순서대로)
    List<ShopAdmin> findAllByUserUuidAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdAsc(
            String userUuid,
            ShopAdminStatus adminStatus
    );

    // 추가: 쇼핑몰의 활동 중인 구성원 수
    long countByShopIdAndAdminStatusAndDeletedAtIsNull(Long shopId, ShopAdminStatus adminStatus);

    // 추가: 여러 쇼핑몰의 활동 중인 구성원 수를 한 번에 조회 ([shopId, 인원수])
    @Query("select a.shopId, count(a) from ShopAdmin a "
            + "where a.shopId in :shopIds and a.adminStatus = :adminStatus and a.deletedAt is null "
            + "group by a.shopId")
    List<Object[]> countGroupByShopId(
            @Param("shopIds") Collection<Long> shopIds,
            @Param("adminStatus") ShopAdminStatus adminStatus
    );

    // 추가: 같은 사용자의 참여 요청이 동시에 들어와도 순서대로 처리되도록 사용자의 관리자 행을 모두 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ShopAdmin a where a.userUuid = :userUuid")
    List<ShopAdmin> findAllByUserUuidForUpdate(@Param("userUuid") String userUuid);
}
