package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopNoticeUpdateRequest(

        @NotBlank(message = "공지 제목은 필수입니다.")
        @Size(max = 200, message = "공지 제목은 200자 이하로 입력해 주세요.")
        String noticeTitle,

        @NotBlank(message = "공지 내용은 필수입니다.")
        String noticeContent,

        Boolean isPinned
) {
}
