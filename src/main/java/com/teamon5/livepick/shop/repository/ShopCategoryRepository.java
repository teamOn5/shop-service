package com.teamon5.livepick.shop.repository;

import java.util.List;

public interface ShopCategoryRepository {

    List<String> findCategoryIdsByShopId(Long shopId);

    void replaceCategories(Long shopId, List<String> categoryIds);
}
