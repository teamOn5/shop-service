package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopInvitationModel;

import java.time.LocalDateTime;

// 쇼핑몰 직원 초대코드 (참여하면 항상 STAFF)
public record InvitationCodeResponse(
        String invitationCode,
        ShopAdminRole defaultRole,
        LocalDateTime updatedAt
) {

    public static InvitationCodeResponse from(ShopInvitationModel invitationModel) {
        return new InvitationCodeResponse(
                invitationModel.getInviteCode(),
                ShopAdminRole.STAFF,
                invitationModel.getCreatedAt()
        );
    }
}
