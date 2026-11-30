package com.teamon5.livepick.shop.dto.request;

import com.teamon5.livepick.shop.model.ShopStatus;
import jakarta.validation.constraints.NotNull;

public record ShopOperatingStatusRequest(

        @NotNull(message = "변경할 영업 상태는 필수입니다.")
        ShopStatus shopStatus
) {
}
