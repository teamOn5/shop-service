package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopAdminHistory;
import com.teamon5.livepick.shop.model.ShopAdminHistoryModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopAdminHistoryRepositoryImpl implements ShopAdminHistoryRepository {

    private final ShopAdminHistoryJpaRepository shopAdminHistoryJpaRepository;

    // 관리자 변경 이력 저장
    @Override
    public ShopAdminHistoryModel save(ShopAdminHistoryModel historyModel) {
        return shopAdminHistoryJpaRepository.save(ShopAdminHistory.from(historyModel)).toModel();
    }
}
