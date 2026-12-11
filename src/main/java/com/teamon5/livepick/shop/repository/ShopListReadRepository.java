package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopReadKey;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

public interface ShopListReadRepository {

    ShopListReadModel save(ShopListReadModel shopListReadModel);

    // MySQL 원본으로 shop-service 소유 필드만 부분 갱신 (문서가 없으면 생성)
    // 다른 서비스 소유 필드(category_list, product_count)는 처음 만들 때만 초기값을 넣고 이후에는 건드리지 않음
    // 저장된 동기화 버전보다 오래된 버전이면 반영하지 않고 false 반환
    boolean upsertShopFields(ShopListReadModel shopListReadModel, long syncVersion);

    // 추가: 저장된 버전이 expectedVersion 그대로일 때만 갱신 (Outbox 정리로 버전을 알 수 없을 때 사용)
    boolean upsertShopFieldsIfVersionUnchanged(ShopListReadModel shopListReadModel, long expectedVersion);

    // 추가: 문서에 저장된 동기화 버전 (문서나 버전 필드가 없으면 비어 있음)
    OptionalLong findSyncVersion(String shopUuid);

    // [추가 2026-12-10] 다른 쇼핑몰 문서와 식별자가 엇갈리는지 확인
    // (_id가 같은데 shop_uuid가 다르거나 없음) 또는 (shop_uuid가 같은데 _id가 다름) 이면 true → 갱신하지 않음
    boolean hasIdentityConflict(Long shopId, String shopUuid);

    // 추가: 삭제됐거나 MySQL에 없는 쇼핑몰 문서 제거 (저장된 버전이 syncVersion 이하일 때만, 지웠으면 true)
    boolean deleteByShopUuid(String shopUuid, long syncVersion);

    // 추가: 저장된 버전이 expectedVersion 그대로일 때만 문서 제거
    boolean deleteByShopUuidIfVersionUnchanged(String shopUuid, long expectedVersion);

    // 추가: 쇼핑몰 ID 순서로 lastShopId 다음 문서를 최대 size개 조회 (백필 고아 문서 정리용)
    List<ShopReadKey> findNextKeys(Long lastShopId, int size);

    Optional<ShopListReadModel> findByShopId(Long shopId);

    Optional<ShopListReadModel> findByShopUuid(String shopUuid);

    Page<ShopListReadModel> findAll(ShopStatus shopStatus, String keyword, int page, int size);
}
