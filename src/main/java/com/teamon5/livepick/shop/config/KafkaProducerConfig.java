package com.teamon5.livepick.shop.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.kafka.autoconfigure.DefaultKafkaProducerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.ProducerFactory;

import java.util.Map;

// 쇼핑몰 이벤트 Kafka Producer 설정
// Spring Boot가 만드는 Producer 설정(브로커 주소, 직렬화 등)은 그대로 두고 타임아웃·전송 보장 값만 덧씌움
// 브로커 주소, 토픽, 파티션, 복제 설정은 인프라 영역이라 여기서 다루지 않음 (docs/outbox-operations.md 참고)
@Slf4j
@Configuration
@EnableConfigurationProperties(ShopKafkaProducerProperties.class)
public class KafkaProducerConfig {

    @Bean
    public DefaultKafkaProducerFactoryCustomizer shopKafkaProducerCustomizer(ShopKafkaProducerProperties properties) {
        return producerFactory -> producerFactory.updateConfigs(Map.of(
                ProducerConfig.MAX_BLOCK_MS_CONFIG, properties.maxBlockMs(),
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, properties.requestTimeoutMs(),
                ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, properties.deliveryTimeoutMs(),
                // 브로커 복제본까지 저장된 뒤 성공으로 보고, 내부 재시도 중에도 중복·순서 뒤바뀜이 없도록 멱등 전송
                ProducerConfig.ACKS_CONFIG, "all",
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true
        ));
    }

    // 실제 Producer에 적용된 값으로 타임아웃 관계를 검사 (잘못되면 서버 시작 실패)
    @Bean
    public ShopKafkaSendTimeouts shopKafkaSendTimeouts(
            ProducerFactory<?, ?> producerFactory,
            ShopKafkaProducerProperties properties
    ) {
        ShopKafkaSendTimeouts timeouts = ShopKafkaSendTimeouts.from(
                producerFactory.getConfigurationProperties(),
                properties.sendWaitMs()
        );

        log.info("Kafka Producer 타임아웃: maxBlockMs={}, requestTimeoutMs={}, lingerMs={}, deliveryTimeoutMs={}, sendWaitMs={}",
                timeouts.maxBlockMs(), timeouts.requestTimeoutMs(), timeouts.lingerMs(),
                timeouts.deliveryTimeoutMs(), timeouts.sendWaitMs());

        return timeouts;
    }
}
