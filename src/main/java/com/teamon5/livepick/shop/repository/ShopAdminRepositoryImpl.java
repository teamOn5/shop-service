package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopAdmin;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopAdminRepositoryImpl implements ShopAdminRepository {

    private final ShopAdminJpaRepository shopAdminJpaRepository;

    // 쇼핑몰에서 활동 중인(삭제되지 않은 ACTIVE) 관리자 조회
    @Override
    public Optional<ShopAdminModel> findActiveByShopIdAndUserUuid(Long shopId, String userUuid) {
        return shopAdminJpaRepository
                .findFirstByShopIdAndUserUuidAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdDesc(
                        shopId, userUuid, ShopAdminStatus.ACTIVE)
                .map(ShopAdmin::toModel);
    }

    // 관리자 정보 저장
    @Override
    public ShopAdminModel save(ShopAdminModel adminModel) {
        return shopAdminJpaRepository.save(ShopAdmin.from(adminModel)).toModel();
    }
}
