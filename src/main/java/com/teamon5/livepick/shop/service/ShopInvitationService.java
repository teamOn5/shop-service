package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.InvitationAcceptResponse;
import com.teamon5.livepick.shop.dto.response.InvitationCodeResponse;

public interface ShopInvitationService {

    // 쇼핑몰 초대코드 조회 (코드가 아직 없으면 새로 발급)
    InvitationCodeResponse getInvitationCode(String shopUuid);

    // 초대코드 재설정 (기존 코드는 바로 사용 중지)
    InvitationCodeResponse resetInvitationCode(String shopUuid);

    // 초대코드로 직원 참여
    // 나중에 회원가입과 함께 참여하는 흐름에서도 그대로 쓸 수 있도록 코드와 사용자 UUID만 받음
    InvitationAcceptResponse acceptInvitation(String invitationCode, String userUuid);
}
