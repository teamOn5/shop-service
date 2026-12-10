package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.document.ShopListRead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.stereotype.Component;

import java.util.List;

// 추가: Read DB(shop_reads) 조회용 인덱스를 서버 시작 시 만들어 둠
// - 이미 같은 인덱스가 있으면 Mongo가 아무것도 하지 않음 (여러 번 실행해도 안전)
// - 문서는 삭제·변경하지 않고 인덱스만 추가
// - 실패(Mongo 연결 불가, shop_uuid 중복 등)해도 서버는 계속 뜨고 경고 로그만 남김 → 원인 해결 후 재시작하면 다시 시도
// - shop.read-db.index.enabled=false 로 끌 수 있음 (기본 켜짐)
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "shop.read-db.index.enabled", havingValue = "true", matchIfMissing = true)
public class ShopReadDbIndexInitializer implements ApplicationRunner {

    static final String COLLECTION = ShopListRead.COLLECTION;
    static final String SHOP_UUID_INDEX = "uk_shop_reads_shop_uuid";
    static final String STATUS_UPDATED_AT_INDEX = "idx_shop_reads_status_updated_at";

    private final MongoTemplate mongoTemplate;

    @Override
    public void run(ApplicationArguments args) {
        createIndexes();
    }

    // 생성에 성공한 인덱스 이름 목록 반환
    public List<String> createIndexes() {
        IndexOperations indexOps = mongoTemplate.indexOps(COLLECTION);

        return java.util.stream.Stream.of(
                        // shopUuid 단건 조회 + 같은 쇼핑몰 문서 중복 방지
                        new Index().on("shop_uuid", Sort.Direction.ASC).unique().named(SHOP_UUID_INDEX),
                        // 목록 조회: 상태 필터 + 수정일 최신순 + 쇼핑몰 ID 보조 정렬
                        new Index()
                                .on("shop_status", Sort.Direction.ASC)
                                .on("updated_at", Sort.Direction.DESC)
                                .on("_id", Sort.Direction.DESC)
                                .named(STATUS_UPDATED_AT_INDEX)
                )
                .filter(index -> create(indexOps, index))
                .map(index -> index.getIndexOptions().getString("name"))
                .toList();
    }

    private boolean create(IndexOperations indexOps, Index index) {
        String name = index.getIndexOptions().getString("name");
        try {
            indexOps.createIndex(index);
            log.info("Read DB 인덱스 확인 완료: {}.{}", COLLECTION, name);
            return true;
        } catch (RuntimeException e) {
            log.warn("Read DB 인덱스 생성 실패 (서버는 계속 실행): {}.{} - {}", COLLECTION, name, e.getMessage());
            return false;
        }
    }
}
