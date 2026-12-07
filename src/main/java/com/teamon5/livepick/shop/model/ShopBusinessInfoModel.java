package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopBusinessInfoModel {

    private Long shopId;
    private String businessNumber;
    private String businessName;
    private String representativeName;
    private String businessAddress;
    private String ecommerceLicenseNumber;
    private Long businessCertificateMediaId;
    private Long salesLicenseMediaId;
    private VerificationStatus verificationStatus;
    private LocalDateTime verifiedAt;
    private LocalDateTime rejectedAt;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 사업자 정보 등록
    public static ShopBusinessInfoModel create(
            Long shopId,
            String businessNumber,
            String businessName,
            String representativeName,
            String businessAddress,
            String ecommerceLicenseNumber,
            Long businessCertificateMediaId,
            Long salesLicenseMediaId
    ) {
        ShopBusinessInfoModel businessInfoModel = ShopBusinessInfoModel.builder()
                .shopId(shopId)
                .build();

        businessInfoModel.update(
                businessNumber,
                businessName,
                representativeName,
                businessAddress,
                ecommerceLicenseNumber,
                businessCertificateMediaId,
                salesLicenseMediaId
        );

        return businessInfoModel;
    }

    // 사업자 정보 수정 (정보가 바뀌면 다시 검증을 받아야 하므로 검증 대기 상태로 변경)
    public void update(
            String businessNumber,
            String businessName,
            String representativeName,
            String businessAddress,
            String ecommerceLicenseNumber,
            Long businessCertificateMediaId,
            Long salesLicenseMediaId
    ) {
        validateRequired(businessNumber, "사업자 등록 번호");
        validateRequired(businessName, "상호명");
        validateRequired(representativeName, "대표자명");
        validateRequired(businessAddress, "사업자 주소");

        this.businessNumber = businessNumber;
        this.businessName = businessName;
        this.representativeName = representativeName;
        this.businessAddress = businessAddress;
        this.ecommerceLicenseNumber = ecommerceLicenseNumber;
        this.businessCertificateMediaId = businessCertificateMediaId;
        this.salesLicenseMediaId = salesLicenseMediaId;

        changeToPending();
    }

    // 사업자 정보 인증 요청
    public void requestVerification() {
        if (verificationStatus == VerificationStatus.VERIFIED) {
            throw new BusinessException(ShopErrorCode.BUSINESS_INFO_ALREADY_VERIFIED);
        }

        changeToPending();
    }

    private void changeToPending() {
        this.verificationStatus = VerificationStatus.PENDING;
        this.verifiedAt = null;
        this.rejectedAt = null;
        this.rejectionReason = null;
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ShopErrorCode.BUSINESS_INFO_REQUIRED, fieldName + "은(는) 필수입니다.");
        }
    }
}
