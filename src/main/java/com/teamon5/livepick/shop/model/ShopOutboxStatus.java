package com.teamon5.livepick.shop.model;

// Outbox 이벤트 전송 상태
public enum ShopOutboxStatus {
    // 아직 Kafka로 보내지 않음 (실패 후 재시도 대기 포함)
    PENDING,
    // Kafka 전송 완료
    SENT,
    // 최대 재시도 횟수를 넘겨 자동 재시도 중단 (확인 후 수동 처리 필요)
    FAILED
}
