package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;

// Service 인터페이스
public interface ShopService {

    // 쇼핑몰 정보 조회
    ShopResponse getShop(String shopUuid);

    // 사용자 화면용 쇼핑몰 정보 조회 (영업·휴업 쇼핑몰만)
    ShopResponse getShopForUser(String shopUuid);

    // 다른 서비스에 제공하는 쇼핑몰 식별자·운영 상태 조회
    InternalShopResponse getShopForInternal(String shopUuid);

    // 쇼핑몰 기본 정보 수정
    // 수정: 로고·배너 연결 시 요청한 사람이 올린 파일인지 확인하도록 요청자 UUID를 함께 받음
    ShopResponse updateShop(String shopUuid, String userUuid, ShopUpdateRequest request);

    // 쇼핑몰 운영 상태 변경
    ShopResponse changeOperatingStatus(String shopUuid, ShopOperatingStatusRequest request);

    // 추가: [내부] 관리자 심사 승인·정지
    InternalShopResponse changeStatusByAdmin(String shopUuid, ShopStatus shopStatus);

    // 고객센터 정보 조회
    ShopCustomerServiceResponse getCustomerService(String shopUuid);

    // 고객센터 정보 수정
    ShopCustomerServiceResponse updateCustomerService(
            String shopUuid,
            ShopCustomerServiceUpdateRequest request
    );
}