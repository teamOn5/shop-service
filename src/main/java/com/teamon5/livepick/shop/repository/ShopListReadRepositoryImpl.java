package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopReadKey;
import com.teamon5.livepick.shop.model.ShopStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import org.bson.Document;

import java.util.List;
import java.util.regex.Pattern;
import java.util.Collection;
import java.util.Optional;
import java.util.OptionalLong;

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

        return upsert(query, shopListReadModel, syncVersion);
    }

    // 추가: 저장된 동기화 버전이 expectedVersion 그대로일 때만 갱신 (버전 값은 유지)
    // MySQL Outbox가 보관 기간(기본 7일)이 지나 정리돼 버전을 알 수 없을 때(=0) 백필이 문서를 바로잡는 데 사용
    // 그 사이 Consumer가 더 최신 버전을 쓰면 조건이 맞지 않아 반영하지 않음 (최신 값을 덮어쓰지 않음)
    @Override
    public boolean upsertShopFieldsIfVersionUnchanged(ShopListReadModel shopListReadModel, long expectedVersion) {
        Query query = Query.query(Criteria.where("shopId").is(shopListReadModel.getShopId())
                .and(SYNC_VERSION_FIELD).is(expectedVersion));

        return upsert(query, shopListReadModel, expectedVersion);
    }

    // 추가: 문서에 저장된 동기화 버전 (문서가 없거나 버전 필드가 없는 예전 문서면 비어 있음)
    @Override
    public OptionalLong findSyncVersion(String shopUuid) {
        // Document로 바로 읽으므로 엔티티 필드명이 아닌 실제 저장 필드명(shop_uuid) 사용
        Query query = Query.query(Criteria.where("shop_uuid").is(shopUuid));
        query.fields().include(SYNC_VERSION_FIELD);

        Document document = mongoTemplate.findOne(query, Document.class, ShopListRead.COLLECTION);

        if (document == null || !(document.get(SYNC_VERSION_FIELD) instanceof Number version)) {
            return OptionalLong.empty();
        }

        return OptionalLong.of(version.longValue());
    }

    // [추가 2026-12-10] 식별자 충돌 확인 (Document로 바로 읽으므로 실제 저장 필드명 _id·shop_uuid 사용)
    @Override
    public boolean hasIdentityConflict(Long shopId, String shopUuid) {
        Query query = Query.query(new Criteria().orOperator(
                Criteria.where("_id").is(shopId).and("shop_uuid").ne(shopUuid),
                Criteria.where("shop_uuid").is(shopUuid).and("_id").ne(shopId)
        ));

        return mongoTemplate.exists(query, ShopListRead.COLLECTION);
    }

    // 추가: 삭제됐거나 MySQL에 없는 쇼핑몰의 문서 제거 (저장된 버전이 syncVersion 이하일 때만)
    @Override
    public boolean deleteByShopUuid(String shopUuid, long syncVersion) {
        Query query = Query.query(Criteria.where("shopUuid").is(shopUuid)
                .orOperator(
                        Criteria.where(SYNC_VERSION_FIELD).exists(false),
                        Criteria.where(SYNC_VERSION_FIELD).lte(syncVersion)
                ));

        return mongoTemplate.remove(query, ShopListRead.class).getDeletedCount() > 0;
    }

    // 추가: 저장된 버전이 expectedVersion 그대로일 때만 문서 제거 (Outbox가 정리돼 버전을 알 수 없을 때)
    @Override
    public boolean deleteByShopUuidIfVersionUnchanged(String shopUuid, long expectedVersion) {
        Query query = Query.query(Criteria.where("shopUuid").is(shopUuid)
                .and(SYNC_VERSION_FIELD).is(expectedVersion));

        return mongoTemplate.remove(query, ShopListRead.class).getDeletedCount() > 0;
    }

    // 추가: 백필의 고아 문서 정리용 - 쇼핑몰 ID(문서 ID)가 lastShopId보다 큰 문서를 ID 순서로 최대 size개 조회
    @Override
    public List<ShopReadKey> findNextKeys(Long lastShopId, int size) {
        // 필드 형식이 다른 예전 문서도 건너뛰지 않도록 엔티티 변환 없이 _id·shop_uuid만 읽음
        Query query = Query.query(Criteria.where("_id").gt(lastShopId))
                .with(Sort.by(Sort.Order.asc("_id")))
                .limit(size);
        query.fields().include("_id").include("shop_uuid");

        return mongoTemplate.find(query, Document.class, ShopListRead.COLLECTION).stream()
                .filter(document -> document.get("_id") instanceof Number)
                .map(document -> new ShopReadKey(
                        ((Number) document.get("_id")).longValue(),
                        document.getString("shop_uuid")
                ))
                .toList();
    }

    private boolean upsert(Query query, ShopListReadModel shopListReadModel, long syncVersion) {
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
                .setOnInsert("productCount", 0L);
        // [삭제 2026-12-10] .setOnInsert("likeCount", 0L) 제거: 쇼핑몰 좋아요 기능 없음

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
    public Page<ShopListReadModel> findAll(ShopStatus shopStatus, String keyword, int page, int size) {
        // 갱신 일시가 같을 때도 페이지 간 순서가 바뀌지 않도록 쇼핑몰 ID를 보조 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("updatedAt"),
                Sort.Order.desc("shopId")
        );

        PageRequest pageRequest = PageRequest.of(page, size, sort);

        // [추가 2026-12-11] 검색어가 있으면 이름·설명 부분 일치 조건을 더해 조회
        if (keyword != null) {
            return search(shopStatus, keyword, pageRequest);
        }

        Page<ShopListRead> shopListReads = shopStatus == null
                ? shopListReadMongoRepository.findByShopStatusIn(ShopStatus.VISIBLE_TO_USER, pageRequest)
                : shopListReadMongoRepository.findByShopStatus(shopStatus, pageRequest);

        return shopListReads.map(ShopListRead::toModel);
    }

    // [추가 2026-12-11] 검색어는 정규식 기호가 아니라 글자 그대로 찾음 (Pattern.quote)
    private Page<ShopListReadModel> search(ShopStatus shopStatus, String keyword, PageRequest pageRequest) {
        Pattern pattern = Pattern.compile(Pattern.quote(keyword), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Collection<ShopStatus> statuses = shopStatus == null ? ShopStatus.VISIBLE_TO_USER : List.of(shopStatus);

        Query query = Query.query(Criteria.where("shopStatus").in(statuses)
                .orOperator(
                        Criteria.where("shopName").regex(pattern),
                        Criteria.where("shopDescription").regex(pattern)
                ));
        long total = mongoTemplate.count(query, ShopListRead.class);
        List<ShopListReadModel> content = mongoTemplate.find(query.with(pageRequest), ShopListRead.class).stream()
                .map(ShopListRead::toModel)
                .toList();

        return new PageImpl<>(content, pageRequest, total);
    }
}
