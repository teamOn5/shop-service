package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopAdminRole;

// 판매자(오너, 직원) API 공통 응답
// 프론트에서 sellerRole로 화면을 구분할 수 있도록 모든 판매자 API 응답에 요청자의 역할을 함께 담음
public record SellerResponse<T>(
        ShopAdminRole sellerRole,
        T data
) {

    public static <T> SellerResponse<T> of(ShopAdminRole sellerRole, T data) {
        return new SellerResponse<>(sellerRole, data);
    }
}
