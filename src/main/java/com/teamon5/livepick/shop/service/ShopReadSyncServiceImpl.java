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
import java.util.OptionalLong;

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
        // 추가: Read DB에 저장된 버전을 MySQL을 읽기 전에 먼저 확인
        // Outbox가 보관 기간이 지나 정리되면 MySQL 버전이 0이 되어, 예전 버전 비교로는 백필이 문서를 고칠 수 없었음
        // → 그때는 "저장된 버전이 그대로일 때만" 갱신해 그 사이 Consumer가 쓴 최신 값을 덮어쓰지 않음
        OptionalLong storedVersion = shopListReadRepository.findSyncVersion(shopUuid);

        // 동기화 버전을 쇼핑몰 정보보다 먼저 읽음
        // → 함께 읽은 쇼핑몰 정보는 항상 이 버전 이후의 값이므로, 버전 비교로 오래된 데이터만 걸러낼 수 있음
        long syncVersion = shopOutboxRepository.findLatestOutboxId(shopUuid);
        boolean outboxCleaned = syncVersion == 0L && storedVersion.isPresent() && storedVersion.getAsLong() > 0L;

        Optional<ShopModel> foundShop = shopRepository.findByShopUuid(shopUuid);

        // 수정: MySQL에 없거나 삭제된 쇼핑몰은 건너뛰기만 하면 Read DB 문서가 계속 남아 목록에 보였음 → 문서 제거
        if (foundShop.isEmpty() || foundShop.get().isDeleted()) {
            boolean removed = outboxCleaned
                    ? shopListReadRepository.deleteByShopUuidIfVersionUnchanged(shopUuid, storedVersion.getAsLong())
                    : shopListReadRepository.deleteByShopUuid(shopUuid, syncVersion);

            if (removed) {
                log.info("Read DB 동기화: MySQL에 없거나 삭제된 쇼핑몰이라 Read DB 문서를 제거했습니다. shopUuid={}", shopUuid);
                return ShopReadSyncResult.REMOVED;
            }

            log.info("Read DB 동기화: MySQL에 없거나 삭제된 쇼핑몰이고 지울 문서가 없습니다. shopUuid={}", shopUuid);
            return foundShop.isEmpty() ? ShopReadSyncResult.SHOP_NOT_FOUND : ShopReadSyncResult.DELETED_SKIPPED;
        }

        ShopModel shopModel = foundShop.get();

        // [추가 2026-12-10] 같은 _id인데 shop_uuid가 다른 문서(다른 환경·다른 쇼핑몰 문서)를 덮어쓰지 않도록 먼저 확인
        // 기존: 바로 upsert → _id가 같으면 다른 쇼핑몰 문서의 Shop 필드가 이 쇼핑몰 값으로 바뀔 수 있었음
        if (shopListReadRepository.hasIdentityConflict(shopModel.getShopId(), shopUuid)) {
            log.warn("Read DB 동기화: 다른 쇼핑몰 문서와 식별자가 충돌해 갱신하지 않습니다. shopId={}, shopUuid={}",
                    shopModel.getShopId(), shopUuid);
            return ShopReadSyncResult.IDENTITY_CONFLICT_SKIPPED;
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

        boolean applied = outboxCleaned
                ? shopListReadRepository.upsertShopFieldsIfVersionUnchanged(shopListReadModel, storedVersion.getAsLong())
                : shopListReadRepository.upsertShopFields(shopListReadModel, syncVersion);

        if (!applied) {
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
