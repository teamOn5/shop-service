package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;

public interface ShopBusinessInfoService {

    ShopBusinessInfoResponse getBusinessInfo(String shopUuid);

    // 수정: 서류 파일 연결 시 요청한 사람이 올린 파일인지 확인하도록 요청자 UUID를 함께 받음
    ShopBusinessInfoResponse updateBusinessInfo(String shopUuid, String userUuid, ShopBusinessInfoUpdateRequest request);

    ShopBusinessInfoResponse requestVerification(String shopUuid);
}
