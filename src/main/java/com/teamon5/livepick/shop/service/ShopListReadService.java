package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopListReadResponse;
import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import org.springframework.data.domain.Page;

public interface ShopListReadService {

    ShopListReadModel saveShopListRead(ShopListReadModel shopListReadModel);

    ShopListReadResponse getShopListRead(String shopUuid);

    Page<ShopListReadResponse> getShopListReads(ShopStatus shopStatus, String keyword, int page, int size);
}
