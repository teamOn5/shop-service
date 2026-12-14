package com.teamon5.livepick.shop.event;

// Outbox 이벤트를 메시지 브로커로 전송
// 전송이 확인될 때까지 기다리고, 실패하면 예외를 던짐
public interface ShopEventSender {

    void send(String topic, String key, String payload);
}
