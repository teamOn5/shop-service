package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopMediaRepository;
import com.teamon5.livepick.shop.repository.ShopOutboxRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.repository.ShopSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopReadSyncServiceImpl implements ShopReadSyncService {

    private final ShopRepository shopRepository;
    private final ShopSubscriptionRepository shopSubscriptionRepository;
    private final ShopMediaRepository shopMediaRepository;
    private final ShopOutboxRepository shopOutboxRepository;
    private final ShopListReadRepository shopListReadRepository;

    // MySQL 원본을 한 트랜잭션에서 읽어 shop-service 소유 필드만 Read DB에 반영
    // 같은 쇼핑몰을 여러 번 동기화해도 결과가 같음 (중복 이벤트에 안전)
    @Override
    @Transactional(readOnly = true)
    public ShopReadSyncResult syncShop(String shopUuid) {
        // 동기화 버전을 쇼핑몰 정보보다 먼저 읽음
        // → 함께 읽은 쇼핑몰 정보는 항상 이 버전 이후의 값이므로, 버전 비교로 오래된 데이터만 걸러낼 수 있음
        long syncVersion = shopOutboxRepository.findLatestOutboxId(shopUuid);

        Optional<ShopModel> foundShop = shopRepository.findByShopUuid(shopUuid);

        if (foundShop.isEmpty()) {
            log.warn("Read DB 동기화: MySQL에 쇼핑몰이 없어 건너뜁니다. shopUuid={}", shopUuid);
            return ShopReadSyncResult.SHOP_NOT_FOUND;
        }

        ShopModel shopModel = foundShop.get();

        if (shopModel.isDeleted()) {
            log.info("Read DB 동기화: 삭제된 쇼핑몰이라 건너뜁니다. shopUuid={}", shopUuid);
            return ShopReadSyncResult.DELETED_SKIPPED;
        }

        ShopListReadModel shopListReadModel = ShopListReadModel.builder()
                .shopId(shopModel.getShopId())
                .shopUuid(shopModel.getShopUuid())
                .shopName(shopModel.getShopName())
                .shopDescription(shopModel.getShopDescription())
                .shopStatus(shopModel.getShopStatus())
                .logoKey(findObjectKey(shopModel.getLogoMediaId()))
                .bannerKey(findObjectKey(shopModel.getBannerMediaId()))
                .subscriberCount(shopSubscriptionRepository.countActiveByShopId(shopModel.getShopId()))
                // 목록 정렬 기준: 쇼핑몰 정보가 실제로 바뀐 시각 (구독자 수 변경으로는 바뀌지 않음)
                .updatedAt(sourceUpdatedAt(shopModel))
                .build();

        if (!shopListReadRepository.upsertShopFields(shopListReadModel, syncVersion)) {
            log.info("Read DB 동기화: 더 최신 버전이 이미 반영돼 있어 건너뜁니다. shopUuid={}, syncVersion={}",
                    shopUuid, syncVersion);
            return ShopReadSyncResult.STALE_SKIPPED;
        }

        return ShopReadSyncResult.SYNCED;
    }

    // 업로드 완료된 파일의 S3 objectKey (Read DB에는 만료되는 URL 대신 objectKey 저장)
    private String findObjectKey(Long mediaId) {
        if (mediaId == null) {
            return null;
        }

        return shopMediaRepository.findByMediaId(mediaId)
                .filter(ShopMediaModel::isCompleted)
                .map(ShopMediaModel::getObjectKey)
                .orElse(null);
    }

    private static LocalDateTime sourceUpdatedAt(ShopModel shopModel) {
        return shopModel.getUpdatedAt() != null ? shopModel.getUpdatedAt() : shopModel.getCreatedAt();
    }
}
