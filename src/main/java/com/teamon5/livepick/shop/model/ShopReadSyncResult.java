package com.teamon5.livepick.shop.model;

// Read DB 동기화 결과
public enum ShopReadSyncResult {
    // MySQL 최신 값으로 반영함
    SYNCED,
    // Read DB에 더 최신 버전이 있어 반영하지 않음 (오래된 데이터 덮어쓰기 방지)
    STALE_SKIPPED,
    // MySQL에 쇼핑몰이 없음
    SHOP_NOT_FOUND,
    // 삭제된 쇼핑몰이라 반영하지 않음
    DELETED_SKIPPED
}
