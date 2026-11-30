package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ShopCategoryUpdateRequest(

        @NotEmpty(message = "카테고리를 1개 이상 선택해 주세요.")
        @Size(max = 3, message = "카테고리는 최대 3개까지 선택할 수 있습니다.")
        List<@NotBlank(message = "카테고리 ID는 비어 있을 수 없습니다.") String> categoryIds
) {
}
