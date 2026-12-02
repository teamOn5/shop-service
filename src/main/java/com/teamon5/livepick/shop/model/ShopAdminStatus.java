package com.teamon5.livepick.shop.model;

// 쇼핑몰 관리자 상태 (shop_admin.admin_status)
// DB 기본값은 ACTIVE, 나머지 값은 승인·거절·정지 컬럼(approved_at, rejected_at, suspended_at)을 보고 정함
public enum ShopAdminStatus {

    PENDING,
    ACTIVE,
    REJECTED,
    SUSPENDED
}
