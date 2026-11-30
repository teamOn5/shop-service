package com.teamon5.livepick.shop.dto.response;

import java.util.List;

public record ShopCategoryResponse(
        String shopUuid,
        List<String> categoryIds
) {
}
