package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopAdminModel;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ShopAdminRepository {

    // 쇼핑몰에서 활동 중인(삭제되지 않은 ACTIVE) 관리자 조회
    Optional<ShopAdminModel> findActiveByShopIdAndUserUuid(Long shopId, String userUuid);

    // 추가: 쇼핑몰의 활동 중인 구성원 목록
    List<ShopAdminModel> findAllActiveByShopId(Long shopId);

    // 추가: 사용자가 활동 중인 쇼핑몰 관리자 행 목록 (오너·직원 모두)
    List<ShopAdminModel> findAllActiveByUserUuid(String userUuid);

    // 추가: 쇼핑몰의 활동 중인 구성원 수
    long countActiveByShopId(Long shopId);

    // 추가: 여러 쇼핑몰의 활동 중인 구성원 수 (쇼핑몰 ID → 인원수)
    Map<Long, Long> countActiveByShopIds(Collection<Long> shopIds);

    // 추가: 같은 사용자의 작업을 한 번에 하나씩 처리하도록 사용자의 관리자 행을 잠금
    void lockByUserUuid(String userUuid);

    ShopAdminModel save(ShopAdminModel adminModel);
}
