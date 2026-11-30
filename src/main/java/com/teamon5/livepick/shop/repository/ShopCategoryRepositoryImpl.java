package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ShopCategoryRepositoryImpl implements ShopCategoryRepository {

    private final ShopCategoryJpaRepository shopCategoryJpaRepository;

    // 쇼핑몰에 등록된 카테고리 UUID 목록 조회
    @Override
    public List<String> findCategoryIdsByShopId(Long shopId) {
        return shopCategoryJpaRepository.findAllByShopId(shopId)
                .stream()
                .map(ShopCategory::getCategoryId)
                .toList();
    }

    // 쇼핑몰 카테고리를 전달받은 목록으로 교체 (기존 카테고리 삭제 후 새로 저장)
    @Override
    @Transactional
    public void replaceCategories(Long shopId, List<String> categoryIds) {
        shopCategoryJpaRepository.deleteAllByShopId(shopId);
        shopCategoryJpaRepository.flush();

        List<ShopCategory> shopCategories = categoryIds.stream()
                .map(categoryId -> ShopCategory.builder()
                        .shopId(shopId)
                        .categoryId(categoryId)
                        .build())
                .toList();

        shopCategoryJpaRepository.saveAll(shopCategories);
    }
}
