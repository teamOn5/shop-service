package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Collection;
import java.util.Optional;

public interface ShopListReadMongoRepository extends MongoRepository<ShopListRead, Long> {

    Page<ShopListRead> findByShopStatus(ShopStatus shopStatus, Pageable pageable);

    // 추가: 여러 운영 상태 중 하나인 쇼핑몰 조회 (사용자에게 보여줄 영업·휴업 쇼핑몰만 조회할 때 사용)
    Page<ShopListRead> findByShopStatusIn(Collection<ShopStatus> shopStatuses, Pageable pageable);

    Optional<ShopListRead> findByShopUuid(String shopUuid);
}
