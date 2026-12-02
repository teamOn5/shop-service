package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopAdminModel;

import java.util.Optional;

public interface ShopAdminRepository {

    // 쇼핑몰에서 활동 중인(삭제되지 않은 ACTIVE) 관리자 조회
    Optional<ShopAdminModel> findActiveByShopIdAndUserUuid(Long shopId, String userUuid);

    ShopAdminModel save(ShopAdminModel adminModel);
}
