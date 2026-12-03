package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

// 수정: 부분 수정(PATCH) 요청 - 보내지 않은 값(null)은 기존 값 유지, 빈 문자열("")은 값 비우기
public record ShopCustomerServiceUpdateRequest(

        @Size(max = 30, message = "고객센터 전화번호는 30자 이하로 입력해 주세요.")
        String customerServicePhone,

        @Email(message = "고객센터 이메일 형식이 올바르지 않습니다.")
        @Size(max = 255, message = "고객센터 이메일은 255자 이하로 입력해 주세요.")
        String customerServiceEmail
) {
}
