package com.teamon5.livepick.shop.dto.response;

import java.util.List;

// 내 쇼핑몰 목록의 그룹 (오너로 운영 중 / 직원으로 참여 중)
public record MyShopGroupResponse(
        int count,
        int max,
        int remaining,
        List<MyShopResponse> shops
) {

    public static MyShopGroupResponse of(List<MyShopResponse> shops, int max) {
        return new MyShopGroupResponse(shops.size(), max, Math.max(0, max - shops.size()), shops);
    }
}
