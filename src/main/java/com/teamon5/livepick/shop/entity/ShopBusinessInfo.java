
package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.VerificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "shop_business_info",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_shop_business_info_business_number",
                        columnNames = "business_number"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopBusinessInfo {

    // 쇼핑몰 1개당 사업자 정보 1개이므로 shop_id를 그대로 기본키로 사용
    @Id
    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "business_number", nullable = false, length = 30)
    private String businessNumber;

    @Column(name = "business_name", nullable = false, length = 100)
    private String businessName;

    @Column(name = "representative_name", nullable = false, length = 100)
    private String representativeName;

    @Column(name = "business_address", nullable = false, length = 500)
    private String businessAddress;

    @Column(name = "ecommerce_license_number", length = 100)
    private String ecommerceLicenseNumber;

    @Column(name = "business_certificate_media_id")
    private Long businessCertificateMediaId;

    @Column(name = "sales_license_media_id")
    private Long salesLicenseMediaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private VerificationStatus verificationStatus;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private ShopBusinessInfo(
            Long shopId,
            String businessNumber,
            String businessName,
            String representativeName,
            String businessAddress,
            String ecommerceLicenseNumber,
            Long businessCertificateMediaId,
            Long salesLicenseMediaId,
            VerificationStatus verificationStatus,
            LocalDateTime verifiedAt,
            LocalDateTime rejectedAt,
            String rejectionReason,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.shopId = shopId;
        this.businessNumber = businessNumber;
        this.businessName = businessName;
        this.representativeName = representativeName;
        this.businessAddress = businessAddress;
        this.ecommerceLicenseNumber = ecommerceLicenseNumber;
        this.businessCertificateMediaId = businessCertificateMediaId;
        this.salesLicenseMediaId = salesLicenseMediaId;
        this.verificationStatus = verificationStatus;
        this.verifiedAt = verifiedAt;
        this.rejectedAt = rejectedAt;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ShopBusinessInfo from(ShopBusinessInfoModel businessInfoModel) {
        return ShopBusinessInfo.builder()
                .shopId(businessInfoModel.getShopId())
                .businessNumber(businessInfoModel.getBusinessNumber())
                .businessName(businessInfoModel.getBusinessName())
                .representativeName(businessInfoModel.getRepresentativeName())
                .businessAddress(businessInfoModel.getBusinessAddress())
                .ecommerceLicenseNumber(businessInfoModel.getEcommerceLicenseNumber())
                .businessCertificateMediaId(businessInfoModel.getBusinessCertificateMediaId())
                .salesLicenseMediaId(businessInfoModel.getSalesLicenseMediaId())
                .verificationStatus(businessInfoModel.getVerificationStatus())
                .verifiedAt(businessInfoModel.getVerifiedAt())
                .rejectedAt(businessInfoModel.getRejectedAt())
                .rejectionReason(businessInfoModel.getRejectionReason())
                .createdAt(businessInfoModel.getCreatedAt())
                .updatedAt(businessInfoModel.getUpdatedAt())
                .build();
    }

    public ShopBusinessInfoModel toModel() {
        return ShopBusinessInfoModel.builder()
                .shopId(shopId)
                .businessNumber(businessNumber)
                .businessName(businessName)
                .representativeName(representativeName)
                .businessAddress(businessAddress)
                .ecommerceLicenseNumber(ecommerceLicenseNumber)
                .businessCertificateMediaId(businessCertificateMediaId)
                .salesLicenseMediaId(salesLicenseMediaId)
                .verificationStatus(verificationStatus)
                .verifiedAt(verifiedAt)
                .rejectedAt(rejectedAt)
                .rejectionReason(rejectionReason)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (verificationStatus == null) {
            verificationStatus = VerificationStatus.PENDING;
        }

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
