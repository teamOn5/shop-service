package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface ShopListReadRepository {

    ShopListReadModel save(ShopListReadModel shopListReadModel);

    // MySQL 원본으로 shop-service 소유 필드만 부분 갱신 (문서가 없으면 생성)
    // 다른 서비스 소유 필드(category_list, product_count, like_count)는 처음 만들 때만 초기값을 넣고 이후에는 건드리지 않음
    // 저장된 동기화 버전보다 오래된 버전이면 반영하지 않고 false 반환
    boolean upsertShopFields(ShopListReadModel shopListReadModel, long syncVersion);

    Optional<ShopListReadModel> findByShopId(Long shopId);

    Optional<ShopListReadModel> findByShopUuid(String shopUuid);

    Page<ShopListReadModel> findAll(ShopStatus shopStatus, int page, int size);
}
