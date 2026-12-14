package com.teamon5.livepick.shop.dto.response;

// 초대코드 참여 결과 (참여한 쇼핑몰)
public record InvitationAcceptResponse(
        String shopUuid,
        String shopName
) {
}
