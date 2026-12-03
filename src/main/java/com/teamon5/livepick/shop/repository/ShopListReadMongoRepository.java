package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ShopListReadMongoRepository extends MongoRepository<ShopListRead, Long> {

    Page<ShopListRead> findByShopStatus(ShopStatus shopStatus, Pageable pageable);

}

