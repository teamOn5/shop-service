package com.teamon5.livepick.shop.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

// Kafka 수신 실패 시 재시도 설정 (Spring Boot 기본 Listener 컨테이너에 자동 적용)
// 1초부터 두 배씩 늘려 최대 30초 간격으로 6번 재시도 (약 1분), 그래도 실패하면 로그를 남기고 다음 메시지로 넘어감
// → 넘어간 쇼핑몰은 같은 쇼핑몰의 다음 이벤트나 백필(shop.read-db.backfill.enabled)로 다시 맞춰짐
@Slf4j
@Configuration
public class KafkaConsumerConfig {

    private static final int MAX_RETRIES = 6;
    private static final long INITIAL_INTERVAL_MILLIS = 1_000L;
    private static final double MULTIPLIER = 2.0;
    private static final long MAX_INTERVAL_MILLIS = 30_000L;

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(MAX_RETRIES);
        backOff.setInitialInterval(INITIAL_INTERVAL_MILLIS);
        backOff.setMultiplier(MULTIPLIER);
        backOff.setMaxInterval(MAX_INTERVAL_MILLIS);

        return new DefaultErrorHandler(
                (record, exception) -> log.error("Kafka 메시지 처리 재시도를 모두 실패해 건너뜁니다. topic={}, partition={}, offset={}, key={}",
                        record.topic(), record.partition(), record.offset(), record.key(), exception),
                backOff
        );
    }
}
