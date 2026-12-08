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

    // 추가: 쇼핑몰 URL 사용 여부
    boolean existsByShopUrl(String shopUrl);

    // 추가: 개설 신청용 - 같은 URL의 행을 잠그고 사용 여부 확인
    boolean existsByShopUrlForUpdate(String shopUrl);

    // Read DB 백필용: 쇼핑몰 ID가 lastShopId보다 큰 쇼핑몰을 ID 순서로 최대 size개 조회
    List<ShopModel> findNextPage(Long lastShopId, int size);

    ShopModel save(ShopModel shopModel);
}
