package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.VerificationStatus;

import java.time.LocalDateTime;

// 추가: 사용자 화면에 공개하는 사업자 정보 (인증 완료된 정보만 내려주고, 서류 파일·반려 정보는 제외)
public record ShopPublicBusinessInfoResponse(
        String shopUuid,
        String businessNumber,
        String businessName,
        String representativeName,
        String businessAddress,
        String ecommerceLicenseNumber,
        VerificationStatus verificationStatus,
        LocalDateTime verifiedAt
) {

    public static ShopPublicBusinessInfoResponse from(String shopUuid, ShopBusinessInfoModel businessInfoModel) {
        return new ShopPublicBusinessInfoResponse(
                shopUuid,
                businessInfoModel.getBusinessNumber(),
                businessInfoModel.getBusinessName(),
                businessInfoModel.getRepresentativeName(),
                businessInfoModel.getBusinessAddress(),
                businessInfoModel.getEcommerceLicenseNumber(),
                businessInfoModel.getVerificationStatus(),
                businessInfoModel.getVerifiedAt()
        );
    }
}
