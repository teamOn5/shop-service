package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;

public interface ShopBusinessInfoService {

    ShopBusinessInfoResponse getBusinessInfo(String shopUuid);

    ShopBusinessInfoResponse updateBusinessInfo(String shopUuid, ShopBusinessInfoUpdateRequest request);

    ShopBusinessInfoResponse requestVerification(String shopUuid);
}
