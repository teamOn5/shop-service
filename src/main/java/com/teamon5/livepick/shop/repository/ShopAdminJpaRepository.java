package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopAdmin;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopAdminJpaRepository extends JpaRepository<ShopAdmin, Long> {

    // 같은 사용자의 행이 여러 개여도 가장 최근 행 하나만 조회
    Optional<ShopAdmin> findFirstByShopIdAndUserUuidAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdDesc(
            Long shopId,
            String userUuid,
            ShopAdminStatus adminStatus
    );
}
