package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopModel;

import java.util.Optional;

// 수정: JPA에 종속되지 않도록 JpaRepository 상속을 제거하고 Model 기준 인터페이스로 변경
public interface ShopRepository {

    Optional<ShopModel> findByShopUuid(String shopUuid);

    ShopModel save(ShopModel shopModel);
}
