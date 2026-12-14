package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.model.VerificationStatus;
import com.teamon5.livepick.shop.repository.ShopBusinessInfoRepository;
import com.teamon5.livepick.shop.repository.ShopOutboxJpaRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

// 관리자 내부 API 동시 요청: 쇼핑몰 행 잠금으로 한 요청씩 처리되는지 확인 (H2)
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "spring.kafka.listener.auto-startup=false"
})
@ActiveProfiles("test")
class InternalShopAdminConcurrencyTest {

    private static final int THREADS = 8;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopBusinessInfoService shopBusinessInfoService;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopBusinessInfoRepository shopBusinessInfoRepository;

    @Autowired
    private ShopOutboxJpaRepository shopOutboxJpaRepository;

    @Test
    void 승인_요청이_동시에_와도_상태_변경_이벤트는_한_번만_발행된다() throws Exception {
        ShopModel shop = saveShop();

        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            tasks.add(() -> shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE));
        }
        List<Throwable> failures = runAtOnce(tasks);

        assertThat(failures).isEmpty();
        assertThat(shopRepository.findByShopUuid(shop.getShopUuid()).orElseThrow().getShopStatus())
                .isEqualTo(ShopStatus.ACTIVE);
        assertThat(countOutbox(shop.getShopUuid())).isEqualTo(1);
    }

    @Test
    void 승인과_반려가_동시에_오면_하나만_반영되고_나머지는_409로_거절된다() throws Exception {
        ShopModel shop = saveShop();
        shopBusinessInfoRepository.save(ShopBusinessInfoModel.create(
                shop.getShopId(),
                uniqueBusinessNumber(),
                "모노아카이브",
                "김모노",
                "서울시 성동구",
                "2026-서울성동-0001",
                null,
                null
        ));

        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            VerificationStatus result = i % 2 == 0 ? VerificationStatus.VERIFIED : VerificationStatus.REJECTED;
            tasks.add(() -> shopBusinessInfoService.applyVerificationResult(
                    shop.getShopUuid(), new InternalVerificationResultRequest(result, "서류 확인 불가")));
        }
        List<Throwable> failures = runAtOnce(tasks);

        VerificationStatus finalStatus = shopBusinessInfoRepository.findByShopId(shop.getShopId())
                .orElseThrow().getVerificationStatus();
        assertThat(finalStatus).isIn(VerificationStatus.VERIFIED, VerificationStatus.REJECTED);
        // 먼저 처리된 결과와 다른 요청(절반)만 409, 같은 결과 요청은 그대로 성공
        assertThat(failures).hasSize(THREADS / 2)
                .allSatisfy(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(ShopErrorCode.VERIFICATION_NOT_REQUESTED));
    }

    private ShopModel saveShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
    }

    private static String uniqueBusinessNumber() {
        long n = Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000_000L);
        return String.format("%03d-%02d-%05d", n % 1000, (n / 1000) % 100, (n / 100_000) % 100_000);
    }

    private long countOutbox(String shopUuid) {
        return shopOutboxJpaRepository.findAll().stream()
                .filter(outbox -> shopUuid.equals(outbox.getAggregateUuid()))
                .count();
    }

    // 모든 요청을 동시에 출발시키고, 실패한 예외만 모아서 반환
    private static List<Throwable> runAtOnce(List<Callable<Object>> tasks) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Object>> futures = new ArrayList<>();
        for (Callable<Object> task : tasks) {
            futures.add(executor.submit(() -> {
                start.await();
                return task.call();
            }));
        }
        start.countDown();

        List<Throwable> failures = new ArrayList<>();
        for (Future<Object> future : futures) {
            try {
                future.get();
            } catch (java.util.concurrent.ExecutionException e) {
                failures.add(e.getCause());
            }
        }
        executor.shutdown();
        return failures;
    }
}
