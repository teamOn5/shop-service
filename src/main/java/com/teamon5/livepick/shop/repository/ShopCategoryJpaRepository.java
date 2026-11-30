package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCategory;
import com.teamon5.livepick.shop.entity.ShopCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShopCategoryJpaRepository extends JpaRepository<ShopCategory, ShopCategoryId> {

    List<ShopCategory> findAllByShopId(Long shopId);

    void deleteAllByShopId(Long shopId);
}
