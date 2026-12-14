package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopAdminStatus;

import java.time.LocalDateTime;

// 쇼핑몰 구성원(오너, 직원) 정보
// 직원의 이름·이메일은 아직 저장하지 않으므로 null일 수 있음
public record ShopMemberResponse(
        Long shopAdminId,
        String userUuid,
        String adminName,
        String adminEmail,
        ShopAdminRole adminRole,
        ShopAdminStatus adminStatus,
        LocalDateTime approvedAt,
        LocalDateTime joinedAt
) {

    public static ShopMemberResponse from(ShopAdminModel adminModel) {
        return new ShopMemberResponse(
                adminModel.getShopAdminId(),
                adminModel.getUserUuid(),
                adminModel.getAdminName(),
                adminModel.getAdminEmail(),
                adminModel.getAdminRole(),
                adminModel.getAdminStatus(),
                adminModel.getApprovedAt(),
                adminModel.getCreatedAt()
        );
    }
}
