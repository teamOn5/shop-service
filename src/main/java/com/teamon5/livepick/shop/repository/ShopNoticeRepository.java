package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopNoticeModel;

import java.util.List;
import java.util.Optional;

public interface ShopNoticeRepository {

    Optional<ShopNoticeModel> findByNoticeUuid(String noticeUuid);

    // 수정: 수정·삭제 작업용으로 공지 행을 잠그고 조회하는 메서드 추가
    Optional<ShopNoticeModel> findByNoticeUuidForUpdate(String noticeUuid);

    List<ShopNoticeModel> findAllByShopId(Long shopId, int page, int size);

    long countByShopId(Long shopId);

    ShopNoticeModel save(ShopNoticeModel noticeModel);
}
