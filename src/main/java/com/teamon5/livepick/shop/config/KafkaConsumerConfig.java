package com.teamon5.livepick.shop.config;

import com.teamon5.livepick.shop.event.ShopReadDbSyncListener;
import com.teamon5.livepick.shop.event.ShopReadSyncRetryQueue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

// Kafka 수신 실패 시 재시도 설정 (Spring Boot 기본 Listener 컨테이너에 자동 적용)
// 1초부터 두 배씩 늘려 최대 30초 간격으로 6번 재시도 (약 1분), 그래도 실패하면 로그를 남기고 다음 메시지로 넘어감
// 수정: 넘어간 쇼핑몰을 재처리 대기열에 기록 → ShopReadSyncRetryScheduler가 주기적으로 다시 동기화
//       (대기열은 메모리라 서버 재시작 시 사라짐 → 그때는 백필 shop.read-db.backfill.enabled 로 맞춤)
@Slf4j
@Configuration
public class KafkaConsumerConfig {

    private static final int MAX_RETRIES = 6;
    private static final long INITIAL_INTERVAL_MILLIS = 1_000L;
    private static final double MULTIPLIER = 2.0;
    private static final long MAX_INTERVAL_MILLIS = 30_000L;

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(ShopReadSyncRetryQueue shopReadSyncRetryQueue) {
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(MAX_RETRIES);
        backOff.setInitialInterval(INITIAL_INTERVAL_MILLIS);
        backOff.setMultiplier(MULTIPLIER);
        backOff.setMaxInterval(MAX_INTERVAL_MILLIS);

        return new DefaultErrorHandler(
                (record, exception) -> {
                    String shopUuid = ShopReadDbSyncListener.resolveShopUuid(record);

                    log.error("Kafka 메시지 처리 재시도를 모두 실패해 재처리 대기열에 넣고 다음 메시지로 넘어갑니다. "
                                    + "topic={}, partition={}, offset={}, shopUuid={}",
                            record.topic(), record.partition(), record.offset(), shopUuid, exception);

                    shopReadSyncRetryQueue.recordFinalFailure(shopUuid);
                },
                backOff
        );
    }
}
