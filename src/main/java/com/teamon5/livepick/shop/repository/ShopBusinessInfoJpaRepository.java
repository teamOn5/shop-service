package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopBusinessInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopBusinessInfoJpaRepository extends JpaRepository<ShopBusinessInfo, Long> {

    boolean existsByBusinessNumber(String businessNumber);
}
