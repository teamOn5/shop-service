package com.teamon5.livepick.shop.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Outbox Relay를 주기적으로 실행 (이전 실행이 끝난 뒤 1초마다)
// shop.outbox.relay.enabled=false 로 끌 수 있음 (기본값: 켜짐, 설정 파일 변경 없음)
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "shop.outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
public class ShopOutboxRelayScheduler {

    private final ShopOutboxRelay shopOutboxRelay;

    @Scheduled(fixedDelayString = "${shop.outbox.relay.fixed-delay-ms:1000}")
    public void relay() {
        try {
            shopOutboxRelay.relay();
        } catch (RuntimeException exception) {
            // DB 오류 등으로 이번 실행이 실패해도 다음 주기에 다시 시도
            log.error("Outbox Relay 실행 실패", exception);
        }
    }
}
