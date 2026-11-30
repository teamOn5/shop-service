package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopJpaRepository extends JpaRepository<Shop, Long> {

    Optional<Shop> findByShopUuid(String shopUuid);
}
