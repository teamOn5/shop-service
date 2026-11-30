package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;

// 수정: Service를 인터페이스와 구현체로 분리하고 Controller와 DTO로 주고받도록 변경
public interface ShopService {

    ShopResponse getShop(String shopUuid);

    ShopResponse updateShop(String shopUuid, ShopUpdateRequest request);

    ShopResponse changeOperatingStatus(String shopUuid, ShopOperatingStatusRequest request);

    ShopCustomerServiceResponse getCustomerService(String shopUuid);

    ShopCustomerServiceResponse updateCustomerService(String shopUuid, ShopCustomerServiceUpdateRequest request);
}
