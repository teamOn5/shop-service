package com.teamon5.livepick.shop.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// Kafka 전송 (메시지 key = aggregate_uuid → 같은 쇼핑몰 이벤트는 같은 파티션으로 가서 순서 유지)
@Component
@RequiredArgsConstructor
public class KafkaShopEventSender implements ShopEventSender {

    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void send(String topic, String key, String payload) {
        try {
            // 브로커가 받았다고 응답할 때까지 기다려야 SENT로 바꿀 수 있음
            kafkaTemplate.send(topic, key, payload).get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Kafka 전송이 중단되었습니다.", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("Kafka 전송에 실패했습니다.", exception);
        }
    }
}
