package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopModel;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShopRepository {

    Optional<ShopModel> findByShopUuid(String shopUuid);

    // 수정: 수정 작업용으로 쇼핑몰 행을 잠그고 조회하는 메서드 추가
    Optional<ShopModel> findByShopUuidForUpdate(String shopUuid);

    // 추가: 쇼핑몰 ID로 행을 잠그고 조회 (초대코드 참여처럼 쇼핑몰 ID만 알 때)
    Optional<ShopModel> findByShopIdForUpdate(Long shopId);

    // 추가: 여러 쇼핑몰을 한 번에 조회 (내 쇼핑몰 목록)
    List<ShopModel> findAllByShopIds(Collection<Long> shopIds);

    ShopModel save(ShopModel shopModel);
}
