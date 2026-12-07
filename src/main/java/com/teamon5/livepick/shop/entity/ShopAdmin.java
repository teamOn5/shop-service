package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// 쇼핑몰 관리자(오너, 직원) 정보
@Entity
// 추가: 사용자별 참여 쇼핑몰 조회와 잠금, 쇼핑몰별 구성원 조회용 인덱스
@Table(
        name = "shop_admin",
        indexes = {
                @Index(name = "idx_shop_admin_user_uuid", columnList = "user_uuid"),
                @Index(name = "idx_shop_admin_shop_id", columnList = "shop_id")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopAdmin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shop_admin_id", nullable = false)
    private Long shopAdminId;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "user_uuid", nullable = false, length = 36)
    private String userUuid;

    @Column(name = "admin_name", length = 100)
    private String adminName;

    @Column(name = "admin_phone", length = 30)
    private String adminPhone;

    @Column(name = "admin_email", length = 255)
    private String adminEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "admin_role", nullable = false, length = 30)
    private ShopAdminRole adminRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "admin_status", nullable = false, length = 30)
    private ShopAdminStatus adminStatus;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "suspended_at")
    private LocalDateTime suspendedAt;

    @Column(name = "suspension_reason", length = 500)
    private String suspensionReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder
    private ShopAdmin(
            Long shopAdminId,
            Long shopId,
            String userUuid,
            String adminName,
            String adminPhone,
            String adminEmail,
            ShopAdminRole adminRole,
            ShopAdminStatus adminStatus,
            LocalDateTime approvedAt,
            LocalDateTime rejectedAt,
            String rejectionReason,
            LocalDateTime suspendedAt,
            String suspensionReason,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime deletedAt
    ) {
        this.shopAdminId = shopAdminId;
        this.shopId = shopId;
        this.userUuid = userUuid;
        this.adminName = adminName;
        this.adminPhone = adminPhone;
        this.adminEmail = adminEmail;
        this.adminRole = adminRole;
        this.adminStatus = adminStatus;
        this.approvedAt = approvedAt;
        this.rejectedAt = rejectedAt;
        this.rejectionReason = rejectionReason;
        this.suspendedAt = suspendedAt;
        this.suspensionReason = suspensionReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    // Model을 Entity로 변환
    public static ShopAdmin from(ShopAdminModel adminModel) {
        return ShopAdmin.builder()
                .shopAdminId(adminModel.getShopAdminId())
                .shopId(adminModel.getShopId())
                .userUuid(adminModel.getUserUuid())
                .adminName(adminModel.getAdminName())
                .adminPhone(adminModel.getAdminPhone())
                .adminEmail(adminModel.getAdminEmail())
                .adminRole(adminModel.getAdminRole())
                .adminStatus(adminModel.getAdminStatus())
                .approvedAt(adminModel.getApprovedAt())
                .rejectedAt(adminModel.getRejectedAt())
                .rejectionReason(adminModel.getRejectionReason())
                .suspendedAt(adminModel.getSuspendedAt())
                .suspensionReason(adminModel.getSuspensionReason())
                .createdAt(adminModel.getCreatedAt())
                .updatedAt(adminModel.getUpdatedAt())
                .deletedAt(adminModel.getDeletedAt())
                .build();
    }

    // Entity를 Model로 변환
    public ShopAdminModel toModel() {
        return ShopAdminModel.builder()
                .shopAdminId(shopAdminId)
                .shopId(shopId)
                .userUuid(userUuid)
                .adminName(adminName)
                .adminPhone(adminPhone)
                .adminEmail(adminEmail)
                .adminRole(adminRole)
                .adminStatus(adminStatus)
                .approvedAt(approvedAt)
                .rejectedAt(rejectedAt)
                .rejectionReason(rejectionReason)
                .suspendedAt(suspendedAt)
                .suspensionReason(suspensionReason)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .build();
    }

    // DB 기본값과 같게 역할은 OWNER, 상태는 ACTIVE로 설정
    @PrePersist
    protected void onCreate() {
        if (adminRole == null) {
            adminRole = ShopAdminRole.OWNER;
        }

        if (adminStatus == null) {
            adminStatus = ShopAdminStatus.ACTIVE;
        }
    }
}
