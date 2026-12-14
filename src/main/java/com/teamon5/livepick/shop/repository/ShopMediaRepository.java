package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopMediaModel;

import java.util.Optional;

public interface ShopMediaRepository {

    Optional<ShopMediaModel> findByMediaId(Long mediaId);

    Optional<ShopMediaModel> findByMediaUuid(String mediaUuid);

    // 업로드 완료 처리용으로 미디어 행을 잠그고 조회
    Optional<ShopMediaModel> findByMediaUuidForUpdate(String mediaUuid);

    ShopMediaModel save(ShopMediaModel mediaModel);
}
