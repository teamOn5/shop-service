package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopUpdateRequest(

        @NotBlank(message = "쇼핑몰 이름은 필수입니다.")
        @Size(max = 100, message = "쇼핑몰 이름은 100자 이하로 입력해 주세요.")
        String shopName,

        String shopDescription,

        @Size(max = 255, message = "쇼핑몰 URL은 255자 이하로 입력해 주세요.")
        String shopUrl,

        @Size(max = 500, message = "쇼핑몰 주소는 500자 이하로 입력해 주세요.")
        String shopAddress
) {
}
