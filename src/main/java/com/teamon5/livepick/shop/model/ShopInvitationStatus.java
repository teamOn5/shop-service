package com.teamon5.livepick.shop.model;

// 쇼핑몰 초대코드 상태 (shop_invitation.invitation_status)
// 쇼핑몰마다 공용 초대코드는 ACTIVE 하나만 있고, 오너가 재설정하면 기존 코드는 REVOKED로 바뀜
public enum ShopInvitationStatus {

    ACTIVE,
    REVOKED
}
