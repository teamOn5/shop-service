package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 초대코드로 쇼핑몰 직원 참여 요청
public record InvitationAcceptRequest(

        @NotBlank(message = "초대코드를 입력해 주세요.")
        @Size(max = 100, message = "초대코드는 100자 이하여야 합니다.")
        String invitationCode
) {
}
