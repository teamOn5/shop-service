package com.teamon5.livepick.shop.config;

import org.apache.kafka.clients.producer.ProducerConfig;

import java.time.Duration;
import java.util.Map;

// 실제 Kafka Producer에 적용되는 최종 타임아웃 값과 Relay 대기 시간
// Spring이 합친 Producer 설정을 Kafka 클라이언트 규칙(ProducerConfig)으로 해석해서 검사함
// → 다른 설정(spring.kafka.producer.* 등)이 섞여도 실제로 쓰이는 값 기준으로 확인
public record ShopKafkaSendTimeouts(
        long maxBlockMs,
        int requestTimeoutMs,
        long lingerMs,
        int deliveryTimeoutMs,
        long sendWaitMs
) {

    // Producer 결과 콜백이 Relay 스레드에 전달되는 데 필요한 여유 시간
    static final long MIN_SEND_WAIT_MARGIN_MS = 1_000L;

    public static ShopKafkaSendTimeouts from(Map<String, Object> producerConfigs, long sendWaitMs) {
        Map<String, Object> parsed = ProducerConfig.configDef().parse(producerConfigs);

        ShopKafkaSendTimeouts timeouts = new ShopKafkaSendTimeouts(
                (Long) parsed.get(ProducerConfig.MAX_BLOCK_MS_CONFIG),
                (Integer) parsed.get(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG),
                (Long) parsed.get(ProducerConfig.LINGER_MS_CONFIG),
                (Integer) parsed.get(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG),
                sendWaitMs
        );
        timeouts.validate();

        return timeouts;
    }

    // 1. delivery.timeout.ms >= linger.ms + request.timeout.ms (Kafka 클라이언트 규칙, 어기면 첫 전송 때 Producer 생성이 실패하므로 미리 검사)
    // 2. send-wait-ms >= delivery.timeout.ms + 여유 시간
    //    → Producer가 성공/실패를 확정한 뒤에 Relay가 결과를 기록함
    //    (반대면 Relay는 실패로 기록하는데 Producer는 계속 보내고 있어서, 나중에 도착 + 재시도 전송으로 중복이 생김)
    private void validate() {
        if (deliveryTimeoutMs < lingerMs + requestTimeoutMs) {
            throw new IllegalStateException(String.format(
                    "Kafka 설정 오류: delivery.timeout.ms(%d)는 linger.ms(%d) + request.timeout.ms(%d) 이상이어야 합니다.",
                    deliveryTimeoutMs, lingerMs, requestTimeoutMs));
        }

        if (sendWaitMs < deliveryTimeoutMs + MIN_SEND_WAIT_MARGIN_MS) {
            throw new IllegalStateException(String.format(
                    "Kafka 설정 오류: shop.kafka.producer.send-wait-ms(%d)는 delivery.timeout.ms(%d) + %d 이상이어야 합니다. "
                            + "더 짧으면 Relay가 실패로 기록한 이벤트를 Producer가 계속 보내 중복 전송이 생길 수 있습니다.",
                    sendWaitMs, deliveryTimeoutMs, MIN_SEND_WAIT_MARGIN_MS));
        }
    }

    public Duration sendWait() {
        return Duration.ofMillis(sendWaitMs);
    }
}
