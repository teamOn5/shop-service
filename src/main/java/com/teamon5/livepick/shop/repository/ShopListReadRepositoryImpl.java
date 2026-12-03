package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.document.ShopListRead;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopListReadRepositoryImpl implements ShopListReadRepository {

    private final ShopListReadMongoRepository shopListReadMongoRepository;

    // 쇼핑몰 목록 조회 데이터 저장 (같은 쇼핑몰 ID가 있으면 덮어쓰기)
    @Override
    public ShopListReadModel save(ShopListReadModel shopListReadModel) {
        ShopListRead savedShopListRead = shopListReadMongoRepository.save(ShopListRead.from(shopListReadModel));

        return savedShopListRead.toModel();
    }

    // 쇼핑몰 ID(문서 ID)로 조회
    @Override
    public Optional<ShopListReadModel> findByShopId(Long shopId) {
        return shopListReadMongoRepository.findById(shopId)
                .map(ShopListRead::toModel);
    }

    // 쇼핑몰 목록 조회 (최근 갱신순, 운영 상태가 없으면 전체 조회)
    @Override
    public Page<ShopListReadModel> findAll(ShopStatus shopStatus, int page, int size) {
        // 갱신 일시가 같을 때도 페이지 간 순서가 바뀌지 않도록 쇼핑몰 ID를 보조 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("updatedAt"),
                Sort.Order.desc("shopId")
        );

        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<ShopListRead> shopListReads = shopStatus == null
                ? shopListReadMongoRepository.findAll(pageRequest)
                : shopListReadMongoRepository.findByShopStatus(shopStatus, pageRequest);

        return shopListReads.map(ShopListRead::toModel);
    }
}
