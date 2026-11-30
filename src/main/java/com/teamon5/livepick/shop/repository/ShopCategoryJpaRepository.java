package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCategory;
import com.teamon5.livepick.shop.entity.ShopCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShopCategoryJpaRepository extends JpaRepository<ShopCategory, ShopCategoryId> {

    List<ShopCategory> findAllByShopId(Long shopId);

    // 수정: 조회 후 한 건씩 삭제하지 않고 DELETE 쿼리 한 번으로 최신 데이터를 삭제
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from ShopCategory c where c.shopId = :shopId")
    void deleteAllByShopId(@Param("shopId") Long shopId);
}
