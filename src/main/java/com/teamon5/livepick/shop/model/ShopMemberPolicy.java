package com.teamon5.livepick.shop.model;

// 쇼핑몰 구성원 인원 제한
public final class ShopMemberPolicy {

    // 쇼핑몰 한 곳의 최대 인원 (오너 1명 포함)
    public static final int MAX_MEMBERS_PER_SHOP = 5;

    // 한 사람이 오너로 운영할 수 있는 최대 쇼핑몰 수
    public static final int MAX_OWNED_SHOPS = 3;

    // 한 사람이 직원으로 참여할 수 있는 최대 쇼핑몰 수
    public static final int MAX_STAFF_SHOPS = 3;

    private ShopMemberPolicy() {
    }
}
