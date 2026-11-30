package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopNoticeModel;

import java.util.List;
import java.util.Optional;

public interface ShopNoticeRepository {

    Optional<ShopNoticeModel> findByNoticeUuid(String noticeUuid);

    List<ShopNoticeModel> findAllByShopId(Long shopId, int page, int size);

    long countByShopId(Long shopId);

    ShopNoticeModel save(ShopNoticeModel noticeModel);
}
