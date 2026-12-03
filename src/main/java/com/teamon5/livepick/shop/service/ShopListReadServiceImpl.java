package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopListReadResponse;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// MongoDB 쇼핑몰 목록 조회 데이터 저장 및 조회
// 현재 트랜잭션 설정은 MySQL(JPA)용이라 MongoDB 작업에는 @Transactional을 사용하지 않음
@Service
@RequiredArgsConstructor
public class ShopListReadServiceImpl implements ShopListReadService {

    private final ShopListReadRepository shopListReadRepository;

    // 쇼핑몰 목록 조회 데이터 저장 (같은 쇼핑몰을 다시 저장하면 최신 값으로 갱신)
    @Override
    public ShopListReadModel saveShopListRead(ShopListReadModel shopListReadModel) {
        shopListReadModel.prepareForSave();

        return shopListReadRepository.save(shopListReadModel);
    }

    // 쇼핑몰 상세 조회 (없으면 404)
    @Override
    public ShopListReadResponse getShopListRead(Long shopId) {
        return shopListReadRepository.findByShopId(shopId)
                .map(ShopListReadResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 쇼핑몰입니다."));
    }

    // 쇼핑몰 목록 조회 (페이지는 0부터, 운영 상태가 없으면 전체 조회)
    @Override
    public Page<ShopListReadResponse> getShopListReads(ShopStatus shopStatus, int page, int size) {
        PageRequestValidator.validate(page, size);

        return shopListReadRepository.findAll(shopStatus, page, size)
                .map(ShopListReadResponse::from);
    }
}
