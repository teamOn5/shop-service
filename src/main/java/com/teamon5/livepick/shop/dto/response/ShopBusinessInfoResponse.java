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
        VerificationStatus verificationStatus,
        LocalDateTime verifiedAt,
        LocalDateTime rejectedAt,
        String rejectionReason,
        LocalDateTime updatedAt
) {

    public static ShopBusinessInfoResponse from(String shopUuid, ShopBusinessInfoModel businessInfoModel) {
        return new ShopBusinessInfoResponse(
                shopUuid,
                businessInfoModel.getBusinessNumber(),
                businessInfoModel.getBusinessName(),
                businessInfoModel.getRepresentativeName(),
                businessInfoModel.getBusinessAddress(),
                businessInfoModel.getEcommerceLicenseNumber(),
                businessInfoModel.getVerificationStatus(),
                businessInfoModel.getVerifiedAt(),
                businessInfoModel.getRejectedAt(),
                businessInfoModel.getRejectionReason(),
                businessInfoModel.getUpdatedAt()
        );
    }
}
