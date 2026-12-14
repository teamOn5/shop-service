package com.teamon5.livepick.shop.model;

// 쇼핑몰 관리자 변경 이력의 작업 유형 (shop_admin_history.action_type)
public enum ShopAdminActionType {

    // 쇼핑몰 개설 신청으로 오너 등록
    CREATED,

    // 초대코드로 직원 합류
    JOINED,

    // 오너가 직원 삭제
    REMOVED
}
