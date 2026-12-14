package com.teamon5.livepick.shop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// 쇼핑몰 이벤트 Kafka Producer 타임아웃 설정 (application.yaml 없이 기본값 사용, 환경변수로 변경 가능)
// - max-block-ms        (SHOP_KAFKA_PRODUCER_MAXBLOCKMS)        : 브로커 정보를 못 받을 때 send()가 멈춰 있는 최대 시간
// - request-timeout-ms  (SHOP_KAFKA_PRODUCER_REQUESTTIMEOUTMS)  : 브로커 요청 한 번의 응답 대기 시간
// - delivery-timeout-ms (SHOP_KAFKA_PRODUCER_DELIVERYTIMEOUTMS) : send() 이후 성공/실패가 확정되기까지의 최대 시간 (내부 재시도 포함)
// - send-wait-ms        (SHOP_KAFKA_PRODUCER_SENDWAITMS)        : Relay가 전송 결과를 기다리는 시간
// send-wait-ms는 delivery-timeout-ms보다 길어야 함 (ShopKafkaSendTimeouts에서 서버 시작 시 검사)
@ConfigurationProperties(prefix = "shop.kafka.producer")
public record ShopKafkaProducerProperties(
        @DefaultValue("5000") long maxBlockMs,
        @DefaultValue("5000") int requestTimeoutMs,
        @DefaultValue("10000") int deliveryTimeoutMs,
        @DefaultValue("15000") long sendWaitMs
) {

    public ShopKafkaProducerProperties {
        requirePositive("max-block-ms", maxBlockMs);
        requirePositive("request-timeout-ms", requestTimeoutMs);
        requirePositive("delivery-timeout-ms", deliveryTimeoutMs);
        requirePositive("send-wait-ms", sendWaitMs);
    }

    private static void requirePositive(String name, long value) {
        if (value <= 0) {
            throw new IllegalArgumentException("shop.kafka.producer." + name + "는 0보다 커야 합니다. (현재 " + value + ")");
        }
    }
}
