package com.teamon5.livepick.shop.event;

import com.teamon5.livepick.shop.model.ShopReadSyncResult;
import com.teamon5.livepick.shop.service.ShopReadSyncService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Consumer 최종 실패 기록 → 주기적 재처리
class ShopReadSyncRetrySchedulerTest {

    private MeterRegistry meterRegistry;
    private ShopReadSyncRetryQueue queue;
    private ShopReadSyncService shopReadSyncService;
    private ShopReadSyncRetryScheduler scheduler;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("meterRegistry", meterRegistry);

        queue = new ShopReadSyncRetryQueue(beanFactory.getBeanProvider(MeterRegistry.class));
        shopReadSyncService = mock(ShopReadSyncService.class);
        scheduler = new ShopReadSyncRetryScheduler(queue, shopReadSyncService);
    }

    @Test
    void 최종_실패한_쇼핑몰은_한_번만_기록되고_지표가_올라간다() {
        queue.recordFinalFailure("shop-1");
        queue.recordFinalFailure("shop-1");
        queue.recordFinalFailure(null);

        assertThat(queue.size()).isEqualTo(1);
        assertThat(meterRegistry.counter("shop.read_db.sync.failed").count()).isEqualTo(3.0);
    }

    @Test
    void 재처리에_성공하면_대기열에서_빠지고_실패하면_다음_실행까지_남는다() {
        queue.add("ok-shop");
        queue.add("fail-shop");
        when(shopReadSyncService.syncShop("ok-shop")).thenReturn(ShopReadSyncResult.SYNCED);
        when(shopReadSyncService.syncShop("fail-shop")).thenThrow(new IllegalStateException("mongo down"));

        assertThat(scheduler.retry()).isEqualTo(1);
        assertThat(queue.drain()).containsExactly("fail-shop");
        verify(shopReadSyncService, times(1)).syncShop("ok-shop");
    }

    @Test
    void 메시지_key가_없으면_이벤트_본문의_aggregateUuid로_쇼핑몰을_찾는다() {
        ConsumerRecord<String, String> withKey = new ConsumerRecord<>("shop.events", 0, 0L, "key-uuid", "{}");
        ConsumerRecord<String, String> withoutKey = new ConsumerRecord<>("shop.events", 0, 1L, null,
                "{\"aggregateUuid\":\"body-uuid\"}");
        ConsumerRecord<String, String> broken = new ConsumerRecord<>("shop.events", 0, 2L, null, "not-json");

        assertThat(ShopReadDbSyncListener.resolveShopUuid(withKey)).isEqualTo("key-uuid");
        assertThat(ShopReadDbSyncListener.resolveShopUuid(withoutKey)).isEqualTo("body-uuid");
        assertThat(ShopReadDbSyncListener.resolveShopUuid(broken)).isNull();
    }
}
