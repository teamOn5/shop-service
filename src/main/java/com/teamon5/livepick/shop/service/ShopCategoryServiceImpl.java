package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCategoryUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCategoryServiceImpl implements ShopCategoryService {

    private static final int MAX_CATEGORY_COUNT = 3;

    private final ShopFinder shopFinder;
    private final ShopCategoryRepository shopCategoryRepository;

    // 쇼핑몰 카테고리 조회
    @Override
    public ShopCategoryResponse getCategories(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);
        List<String> categoryIds = shopCategoryRepository.findCategoryIdsByShopId(shopModel.getShopId());

        return new ShopCategoryResponse(shopUuid, categoryIds);
    }

    // 쇼핑몰 대표 카테고리 설정 (전달받은 목록으로 교체, 최대 3개)
    @Override
    @Transactional
    public ShopCategoryResponse updateCategories(String shopUuid, ShopCategoryUpdateRequest request) {
        List<String> categoryIds = request.categoryIds();

        validateCategoryIds(categoryIds);

        // 수정: 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        shopCategoryRepository.replaceCategories(shopModel.getShopId(), categoryIds);

        return new ShopCategoryResponse(shopUuid, categoryIds);
    }

    private void validateCategoryIds(List<String> categoryIds) {
        if (categoryIds.isEmpty() || categoryIds.size() > MAX_CATEGORY_COUNT) {
            throw new IllegalArgumentException("카테고리는 1개 이상 " + MAX_CATEGORY_COUNT + "개 이하로 선택해 주세요.");
        }

        if (new HashSet<>(categoryIds).size() != categoryIds.size()) {
            throw new IllegalArgumentException("같은 카테고리를 중복으로 선택할 수 없습니다.");
        }
    }
}
