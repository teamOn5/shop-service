package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.repository.ShopListReadRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

// [추가 2026-12-10] 백필 실행 여부(enabled)와 고아 문서 제거 여부(remove-orphans)가 서로 독립적으로 동작하는지 확인
// DEV compose가 넘기는 환경변수 이름(SHOP_READ_DB_BACKFILL_*)이 실제 설정으로 읽히는지도 확인
class ShopReadDbBackfillSettingsTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(ShopRepository.class, () -> mock(ShopRepository.class))
            .withBean(ShopListReadRepository.class, () -> mock(ShopListReadRepository.class))
            .withBean(ShopReadSyncService.class, () -> mock(ShopReadSyncService.class))
            .withUserConfiguration(ShopReadDbBackfillRunner.class);

    @Test
    void 아무_설정이_없으면_백필이_등록되지_않는다() {
        contextRunner.run(context -> assertThat(context).doesNotHaveBean(ShopReadDbBackfillRunner.class));
    }

    @Test
    void 고아_문서_제거만_켜도_백필은_실행되지_않는다() {
        contextRunner.withPropertyValues("shop.read-db.backfill.remove-orphans=true")
                .run(context -> assertThat(context).doesNotHaveBean(ShopReadDbBackfillRunner.class));
    }

    @Test
    void 백필을_켜고_제거_설정이_없으면_기존처럼_고아_문서_제거가_켜진다() {
        contextRunner.withPropertyValues("shop.read-db.backfill.enabled=true")
                .run(context -> assertThat(removeOrphans(context.getBean(ShopReadDbBackfillRunner.class))).isTrue());
    }

    @Test
    void 백필을_켜고_제거를_끄면_채우기만_한다() {
        contextRunner.withPropertyValues(
                        "shop.read-db.backfill.enabled=true",
                        "shop.read-db.backfill.remove-orphans=false")
                .run(context -> assertThat(removeOrphans(context.getBean(ShopReadDbBackfillRunner.class))).isFalse());
    }

    @Test
    void 백필을_끄면_제거_설정과_관계없이_등록되지_않는다() {
        contextRunner.withPropertyValues(
                        "shop.read-db.backfill.enabled=false",
                        "shop.read-db.backfill.remove-orphans=false")
                .run(context -> assertThat(context).doesNotHaveBean(ShopReadDbBackfillRunner.class));
    }

    @Test
    void DEV_compose_환경변수_이름으로도_두_설정이_각각_읽힌다() {
        environmentRunner(Map.of(
                "SHOP_READ_DB_BACKFILL_ENABLED", "true",
                "SHOP_READ_DB_BACKFILL_REMOVE_ORPHANS", "false"))
                .run(context -> assertThat(removeOrphans(context.getBean(ShopReadDbBackfillRunner.class))).isFalse());

        // compose 기본값(둘 다 false) = 일반 배포 → 백필 없음
        environmentRunner(Map.of(
                "SHOP_READ_DB_BACKFILL_ENABLED", "false",
                "SHOP_READ_DB_BACKFILL_REMOVE_ORPHANS", "false"))
                .run(context -> assertThat(context).doesNotHaveBean(ShopReadDbBackfillRunner.class));
    }

    private static ApplicationContextRunner environmentRunner(Map<String, Object> environmentVariables) {
        return new ApplicationContextRunner(() -> {
            AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
            context.getEnvironment().getPropertySources()
                    .addFirst(new SystemEnvironmentPropertySource("testEnvironment", environmentVariables));
            return context;
        })
                .withBean(ShopRepository.class, () -> mock(ShopRepository.class))
                .withBean(ShopListReadRepository.class, () -> mock(ShopListReadRepository.class))
                .withBean(ShopReadSyncService.class, () -> mock(ShopReadSyncService.class))
                .withUserConfiguration(ShopReadDbBackfillRunner.class);
    }

    private static boolean removeOrphans(ShopReadDbBackfillRunner runner) {
        return (boolean) ReflectionTestUtils.getField(runner, "removeOrphans");
    }
}
