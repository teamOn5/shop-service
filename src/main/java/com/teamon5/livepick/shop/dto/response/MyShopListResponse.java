package com.teamon5.livepick.shop.dto.response;

// 내 쇼핑몰 목록 (승인 대기·정지 쇼핑몰도 포함, 화면에서 상태로 구분)
public record MyShopListResponse(
        MyShopGroupResponse ownedShops,
        MyShopGroupResponse staffShops,
        int maxMembersPerShop
) {
}
