package com.teamon5.livepick.shop.event;

import lombok.Getter;

// Kafka 전송 실패
// retriable = true : 브로커 장애·타임아웃처럼 다시 보내면 성공할 수 있는 오류 → 기존 PR4 재시도 정책
// retriable = false: 메시지 자체 문제(크기 초과, 직렬화 실패)라 다시 보내도 실패하는 오류 → 바로 FAILED
@Getter
public class ShopEventSendException extends RuntimeException {

    private final boolean retriable;

    public ShopEventSendException(String message, boolean retriable, Throwable cause) {
        super(message, cause);
        this.retriable = retriable;
    }
}
