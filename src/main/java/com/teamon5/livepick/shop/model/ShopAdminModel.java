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
public class ShopAdminModel {

    private Long shopAdminId;
    private Long shopId;
    private String userUuid;
    private String adminName;
    private String adminPhone;
    private String adminEmail;
    private ShopAdminRole adminRole;
    private ShopAdminStatus adminStatus;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private String rejectionReason;
    private LocalDateTime suspendedAt;
    private String suspensionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    // 추가: 쇼핑몰을 처음 만든 사람은 오너
    public static ShopAdminModel createOwner(Long shopId, String userUuid) {
        return ShopAdminModel.builder()
                .shopId(shopId)
                .userUuid(userUuid)
                .adminRole(ShopAdminRole.OWNER)
                .adminStatus(ShopAdminStatus.ACTIVE)
                .approvedAt(LocalDateTime.now())
                .build();
    }

    // 추가: 초대코드로 참여한 직원 (승인 절차 없이 바로 활동)
    public static ShopAdminModel joinAsStaff(Long shopId, String userUuid) {
        return ShopAdminModel.builder()
                .shopId(shopId)
                .userUuid(userUuid)
                .adminRole(ShopAdminRole.STAFF)
                .adminStatus(ShopAdminStatus.ACTIVE)
                .approvedAt(LocalDateTime.now())
                .build();
    }

    // 추가: 직원 삭제 (행은 남기고 삭제 일시만 기록, 오너는 삭제 불가)
    public void remove() {
        if (isOwner()) {
            throw new BusinessException(ShopErrorCode.OWNER_NOT_REMOVABLE);
        }

        this.deletedAt = LocalDateTime.now();
    }

    public boolean isOwner() {
        return adminRole == ShopAdminRole.OWNER;
    }

    public boolean isStaff() {
        return adminRole == ShopAdminRole.STAFF;
    }
}
