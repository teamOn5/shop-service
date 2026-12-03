package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;

import java.util.Optional;

public interface ShopBusinessInfoRepository {

    Optional<ShopBusinessInfoModel> findByShopId(Long shopId);

    boolean existsByBusinessNumber(String businessNumber);

    // 수정: 사업자 정보 수정 시 자기 자신을 제외하고 사업자 번호 중복 확인 (동시 요청 대비 잠금 조회)
    boolean existsByBusinessNumberAndShopIdNotForUpdate(String businessNumber, Long shopId);

    ShopBusinessInfoModel save(ShopBusinessInfoModel businessInfoModel);
}