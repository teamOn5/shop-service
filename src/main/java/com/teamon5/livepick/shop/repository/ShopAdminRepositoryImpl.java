package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopAdmin;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    // 추가: 쇼핑몰의 활동 중인 구성원 목록
    @Override
    public List<ShopAdminModel> findAllActiveByShopId(Long shopId) {
        return shopAdminJpaRepository
                .findAllByShopIdAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdAsc(shopId, ShopAdminStatus.ACTIVE)
                .stream()
                .map(ShopAdmin::toModel)
                .toList();
    }

    // 추가: 사용자가 활동 중인 쇼핑몰 관리자 행 목록
    @Override
    public List<ShopAdminModel> findAllActiveByUserUuid(String userUuid) {
        return shopAdminJpaRepository
                .findAllByUserUuidAndAdminStatusAndDeletedAtIsNullOrderByShopAdminIdAsc(userUuid, ShopAdminStatus.ACTIVE)
                .stream()
                .map(ShopAdmin::toModel)
                .toList();
    }

    // 추가: 쇼핑몰의 활동 중인 구성원 수
    @Override
    public long countActiveByShopId(Long shopId) {
        return shopAdminJpaRepository.countByShopIdAndAdminStatusAndDeletedAtIsNull(shopId, ShopAdminStatus.ACTIVE);
    }

    // 추가: 여러 쇼핑몰의 활동 중인 구성원 수
    @Override
    public Map<Long, Long> countActiveByShopIds(Collection<Long> shopIds) {
        Map<Long, Long> memberCounts = new HashMap<>();

        if (shopIds.isEmpty()) {
            return memberCounts;
        }

        for (Object[] row : shopAdminJpaRepository.countGroupByShopId(shopIds, ShopAdminStatus.ACTIVE)) {
            memberCounts.put((Long) row[0], (Long) row[1]);
        }

        return memberCounts;
    }

    // 추가: 사용자의 관리자 행을 잠금 (조회 결과는 사용하지 않음)
    @Override
    public void lockByUserUuid(String userUuid) {
        shopAdminJpaRepository.findAllByUserUuidForUpdate(userUuid);
    }

    // 관리자 정보 저장
    @Override
    public ShopAdminModel save(ShopAdminModel adminModel) {
        return shopAdminJpaRepository.save(ShopAdmin.from(adminModel)).toModel();
    }
}
