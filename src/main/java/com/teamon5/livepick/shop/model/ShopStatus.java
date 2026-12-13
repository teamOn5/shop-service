
package com.teamon5.livepick.shop.model;

import java.util.List;

public enum ShopStatus {

    PENDING,
    ACTIVE,
    INACTIVE,
    SUSPENDED;

    // 사용자 화면에 보여줄 수 있는 상태 (영업, 휴업)
    public static final List<ShopStatus> VISIBLE_TO_USER = List.of(ACTIVE, INACTIVE);

    public static boolean isVisibleToUser(ShopStatus shopStatus) {
        return VISIBLE_TO_USER.contains(shopStatus);
    }
}
