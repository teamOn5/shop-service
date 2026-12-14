package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.VerificationStatus;

import java.time.LocalDateTime;

public record ShopBusinessInfoResponse(
        String shopUuid,
        String businessNumber,
        String businessName,
        String representativeName,
        String businessAddress,
        String ecommerceLicenseNumber,
        // 추가: 사업자 서류 조회용 임시 URL (판매자 API에서만 내려줌, 일정 시간 뒤 만료)
        String businessCertificateUrl,
        String salesLicenseUrl,
        VerificationStatus verificationStatus,
        LocalDateTime verifiedAt,
        LocalDateTime rejectedAt,
        String rejectionReason,
        LocalDateTime updatedAt
) {

    // 수정: 사업자 서류 임시 URL을 함께 받음 (URL은 Service에서 발급)
    public static ShopBusinessInfoResponse from(
            String shopUuid,
            ShopBusinessInfoModel businessInfoModel,
            String businessCertificateUrl,
            String salesLicenseUrl
    ) {
        return new ShopBusinessInfoResponse(
                shopUuid,
                businessInfoModel.getBusinessNumber(),
                businessInfoModel.getBusinessName(),
                businessInfoModel.getRepresentativeName(),
                businessInfoModel.getBusinessAddress(),
                businessInfoModel.getEcommerceLicenseNumber(),
                businessCertificateUrl,
                salesLicenseUrl,
                businessInfoModel.getVerificationStatus(),
                businessInfoModel.getVerifiedAt(),
                businessInfoModel.getRejectedAt(),
                businessInfoModel.getRejectionReason(),
                businessInfoModel.getUpdatedAt()
        );
    }
}
