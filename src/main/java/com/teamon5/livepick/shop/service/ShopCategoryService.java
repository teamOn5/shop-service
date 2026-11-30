package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCategoryUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;

public interface ShopCategoryService {

    ShopCategoryResponse getCategories(String shopUuid);

    ShopCategoryResponse updateCategories(String shopUuid, ShopCategoryUpdateRequest request);
}
