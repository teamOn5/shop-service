package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopListReadRepositoryImpl implements ShopListReadRepository {

    // 동기화 버전 (MySQL 쇼핑몰별 최신 outbox_id) - 오래된 데이터가 최신 데이터를 덮어쓰지 않도록 비교
    static final String SYNC_VERSION_FIELD = "sync_version";

    private final ShopListReadMongoRepository shopListReadMongoRepository;
    private final MongoTemplate mongoTemplate;

    // 쇼핑몰 목록 조회 데이터 저장 (같은 쇼핑몰 ID가 있으면 덮어쓰기)
    @Override
    public ShopListReadModel save(ShopListReadModel shopListReadModel) {
        ShopListRead savedShopListRead = shopListReadMongoRepository.save(ShopListRead.from(shopListReadModel));

        return savedShopListRead.toModel();
    }

    // MySQL 원본으로 shop-service 소유 필드만 부분 갱신 (없으면 생성)
    // 조건: 문서가 없거나, 동기화 버전이 없거나(기존 문서), 저장된 버전 <= 이번 버전
    // 저장된 버전이 더 크면 조건에 맞는 문서가 없어 새로 만들려다 _id 중복으로 실패 → 오래된 데이터로 보고 반영하지 않음
    @Override
    public boolean upsertShopFields(ShopListReadModel shopListReadModel, long syncVersion) {
        Query query = Query.query(Criteria.where("shopId").is(shopListReadModel.getShopId())
                .orOperator(
                        Criteria.where(SYNC_VERSION_FIELD).exists(false),
                        Criteria.where(SYNC_VERSION_FIELD).lte(syncVersion)
                ));

        Update update = new Update()
                // shop-service 소유 필드 (MySQL 원본)
                .set("shopUuid", shopListReadModel.getShopUuid())
                .set("shopName", shopListReadModel.getShopName())
                .set("shopDescription", shopListReadModel.getShopDescription())
                .set("shopStatus", shopListReadModel.getShopStatus())
                .set("logoKey", shopListReadModel.getLogoKey())
                .set("bannerKey", shopListReadModel.getBannerKey())
                .set("subscriberCount", shopListReadModel.getSubscriberCount())
                .set("updatedAt", shopListReadModel.getUpdatedAt())
                .set(SYNC_VERSION_FIELD, syncVersion)
                // 다른 서비스 소유 필드는 문서를 처음 만들 때만 초기값
                .setOnInsert("categoryList", List.of())
                .setOnInsert("productCount", 0L)
                .setOnInsert("likeCount", 0L);

        try {
            mongoTemplate.upsert(query, update, ShopListRead.class);
            return true;
        } catch (DuplicateKeyException exception) {
            return false;
        }
    }

    // 쇼핑몰 ID(문서 ID)로 조회
    @Override
    public Optional<ShopListReadModel> findByShopId(Long shopId) {
        return shopListReadMongoRepository.findById(shopId)
                .map(ShopListRead::toModel);
    }

    // 쇼핑몰 UUID로 조회 (화면·다른 서비스는 UUID로 쇼핑몰을 가리킴)
    @Override
    public Optional<ShopListReadModel> findByShopUuid(String shopUuid) {
        return shopListReadMongoRepository.findByShopUuid(shopUuid)
                .map(ShopListRead::toModel);
    }

    // 쇼핑몰 목록 조회 (최근 갱신순)
    // 수정: 운영 상태가 없으면 전체가 아니라 사용자에게 보여줄 영업·휴업 쇼핑몰만 조회
    @Override
    public Page<ShopListReadModel> findAll(ShopStatus shopStatus, int page, int size) {
        // 갱신 일시가 같을 때도 페이지 간 순서가 바뀌지 않도록 쇼핑몰 ID를 보조 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("updatedAt"),
                Sort.Order.desc("shopId")
        );

        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<ShopListRead> shopListReads = shopStatus == null
                ? shopListReadMongoRepository.findByShopStatusIn(ShopStatus.VISIBLE_TO_USER, pageRequest)
                : shopListReadMongoRepository.findByShopStatus(shopStatus, pageRequest);

        return shopListReads.map(ShopListRead::toModel);
    }
}
