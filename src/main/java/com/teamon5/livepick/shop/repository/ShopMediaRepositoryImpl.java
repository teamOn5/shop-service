package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopMedia;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopMediaRepositoryImpl implements ShopMediaRepository {

    private final ShopMediaJpaRepository shopMediaJpaRepository;

    // 미디어 ID로 조회 (쇼핑몰·사업자 정보에 연결된 파일 조회용)
    @Override
    public Optional<ShopMediaModel> findByMediaId(Long mediaId) {
        return shopMediaJpaRepository.findById(mediaId)
                .map(ShopMedia::toModel);
    }

    // 미디어 UUID로 조회 (화면은 UUID로 파일을 가리킴)
    @Override
    public Optional<ShopMediaModel> findByMediaUuid(String mediaUuid) {
        return shopMediaJpaRepository.findFirstByMediaUuid(mediaUuid)
                .map(ShopMedia::toModel);
    }

    // 미디어 행을 잠그고 조회
    @Override
    public Optional<ShopMediaModel> findByMediaUuidForUpdate(String mediaUuid) {
        return shopMediaJpaRepository.findByMediaUuidForUpdate(mediaUuid)
                .map(ShopMedia::toModel);
    }

    // 미디어 저장
    @Override
    public ShopMediaModel save(ShopMediaModel mediaModel) {
        return shopMediaJpaRepository.save(ShopMedia.from(mediaModel)).toModel();
    }
}
