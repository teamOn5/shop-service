package com.teamon5.livepick.shop.dto.request;

import com.teamon5.livepick.shop.model.ShopStatus;
import jakarta.validation.constraints.NotNull;

// [내부] 관리자 쇼핑몰 심사 승인(ACTIVE)·정지(SUSPENDED) 요청
public record InternalShopStatusRequest(

        @NotNull(message = "변경할 쇼핑몰 상태는 필수입니다.")
        ShopStatus shopStatus
) {
}
