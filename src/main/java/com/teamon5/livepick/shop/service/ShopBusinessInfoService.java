package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;

public interface ShopBusinessInfoService {

    ShopBusinessInfoResponse getBusinessInfo(String shopUuid);

    // 수정: 서류 파일 연결 시 요청한 사람이 올린 파일인지 확인하도록 요청자 UUID를 함께 받음
    ShopBusinessInfoResponse updateBusinessInfo(String shopUuid, String userUuid, ShopBusinessInfoUpdateRequest request);

    ShopBusinessInfoResponse requestVerification(String shopUuid);

    // 추가: [내부] 관리자 사업자 인증 결과 반영
    ShopBusinessInfoResponse applyVerificationResult(String shopUuid, InternalVerificationResultRequest request);

    // 추가: 사용자 화면용 사업자 정보 조회 (인증 완료된 정보만, 없으면 null)
    ShopPublicBusinessInfoResponse getPublicBusinessInfo(String shopUuid);
}
