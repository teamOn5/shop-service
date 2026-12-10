package com.teamon5.livepick.shop.event;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// 추가: Read DB 동기화를 재시도까지 모두 실패한 쇼핑몰 기록 (Consumer 최종 실패 기록·재처리)
// - Kafka 메시지는 이미 지나갔으므로 "어느 쇼핑몰을 다시 맞춰야 하는지"만 기억했다가 ShopReadSyncRetryScheduler가 다시 동기화
// - 동기화는 항상 MySQL 최신 값을 다시 읽고 버전을 비교하므로, 나중에 다시 실행해도 순서가 꼬이거나 오래된 값으로 덮어쓰지 않음
// - DB 테이블·Kafka 토픽을 새로 만들지 않기 위해 메모리에 둠 → 서버가 재시작되면 사라지므로 그때는 백필로 맞춤
// - 실패 건수는 Prometheus 지표 shop_read_db_sync_failed_total 로 확인 (알림 기준으로 사용 가능)
@Slf4j
@Component
public class ShopReadSyncRetryQueue {

    // 장애가 길어져도 메모리를 무한히 쓰지 않도록 상한을 둠 (넘으면 로그만 남기고 백필로 맞춤)
    static final int MAX_SIZE = 10_000;

    private final Set<String> pendingShopUuids = ConcurrentHashMap.newKeySet();
    private final Counter failedCounter;

    public ShopReadSyncRetryQueue(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable(SimpleMeterRegistry::new);

        this.failedCounter = Counter.builder("shop.read_db.sync.failed")
                .description("Read DB 동기화가 Kafka 재시도까지 모두 실패한 메시지 수")
                .register(meterRegistry);
    }

    // Kafka 재시도를 모두 실패한 메시지 기록
    public void recordFinalFailure(String shopUuid) {
        failedCounter.increment();

        if (shopUuid == null || shopUuid.isBlank()) {
            log.error("Read DB 동기화 최종 실패: 쇼핑몰 UUID를 알 수 없어 재처리 대상에 넣지 못했습니다. 백필로 맞춰 주세요.");
            return;
        }

        add(shopUuid);
    }

    // 다시 동기화할 쇼핑몰 추가 (같은 쇼핑몰은 한 번만 남음)
    public void add(String shopUuid) {
        if (pendingShopUuids.size() >= MAX_SIZE && !pendingShopUuids.contains(shopUuid)) {
            log.error("Read DB 재처리 대기열이 가득 차 추가하지 못했습니다 ({}건). 백필로 맞춰 주세요. shopUuid={}",
                    MAX_SIZE, shopUuid);
            return;
        }

        pendingShopUuids.add(shopUuid);
    }

    // 대기 중인 쇼핑몰을 모두 꺼냄 (꺼낸 뒤 실패하면 호출한 쪽이 다시 add)
    public List<String> drain() {
        List<String> drained = new ArrayList<>();

        for (String shopUuid : pendingShopUuids) {
            if (pendingShopUuids.remove(shopUuid)) {
                drained.add(shopUuid);
            }
        }

        return drained;
    }

    public int size() {
        return pendingShopUuids.size();
    }
}
