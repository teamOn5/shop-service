package com.teamon5.livepick.shop.model;

// Read DB 동기화 결과
public enum ShopReadSyncResult {
    // MySQL 최신 값으로 반영함
    SYNCED,
    // Read DB에 더 최신 버전이 있어 반영하지 않음 (오래된 데이터 덮어쓰기 방지)
    STALE_SKIPPED,
    // MySQL에 쇼핑몰이 없고 Read DB에도 지울 문서가 없음
    SHOP_NOT_FOUND,
    // 삭제된 쇼핑몰이고 Read DB에도 지울 문서가 없음
    DELETED_SKIPPED,
    // 추가: MySQL에 없거나 삭제된 쇼핑몰이라 Read DB 문서를 제거함
    REMOVED,
    // [추가 2026-12-10] Read DB에 같은 _id(쇼핑몰 ID)인데 shop_uuid가 다른 문서, 또는 같은 shop_uuid인데 _id가 다른 문서가 있음
    // → 다른 쇼핑몰(다른 환경) 문서일 수 있어 덮어쓰지 않고 건너뜀 (일반 건너뛰기·실패와 구분)
    IDENTITY_CONFLICT_SKIPPED
}
