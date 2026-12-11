package com.teamon5.livepick.shop.controller;

import com.msa.common.auth.internal.InternalToken;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// [추가 2026-12-10] 내부 API GET /api/v1/internal/shops/{shopUuid}/subscribers
// 실제 Spring 컨텍스트 + MySQL 모드 H2 + common-auth ENFORCE(운영 목표 설정)로
// 다른 서비스가 FeignClient로 호출하는 것과 같은 요청(X-Internal-Token만, 계정 헤더 없음)을 보내 확인
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false",
        "common.auth.internal-token.mode=ENFORCE",
        "common.auth.internal-token.secret=" + InternalShopSubscribersIntegrationTest.SECRET
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InternalShopSubscribersIntegrationTest {

    // 테스트 전용 값 (32바이트 이상). 실제 INTERNAL_TOKEN_SECRET과 무관
    static final String SECRET = "shop-internal-subscribers-test-secret-0123";

    private static final String URL = "/api/v1/internal/shops/{shopUuid}/subscribers";
    private static final String ACCOUNT_ID = "X-Account-Id";
    private static final String USER_ROLE = "X-User-Role";
    private static final String INTERNAL_TOKEN = "X-Internal-Token";

    // 호출하는 서비스가 같은 비밀 키로 만드는 서명 (계정 없음 → sign(null, null))
    private final InternalToken serviceToken = new InternalToken(SECRET, Clock.systemUTC(), Duration.ofSeconds(60));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopAdminRepository shopAdminRepository;

    @Autowired
    private ShopService shopService;

    @Autowired
    private ShopSubscriptionService shopSubscriptionService;

    private String shopUuid;
    private String owner;

    @BeforeEach
    void setUp() {
        owner = UUID.randomUUID().toString();
        shopUuid = createActiveShop(owner);
    }

    // 1. 정상 쇼핑몰 UUID로 조회 (계정 헤더 없이 서비스 서명만으로 호출)
    @Test
    void 정상_쇼핑몰의_구독자_목록을_본문만으로_반환한다() throws Exception {
        String member = UUID.randomUUID().toString();
        shopSubscriptionService.subscribe(shopUuid, member);

        String body = mockMvc.perform(asService(get(URL, shopUuid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(member))
                .andExpect(jsonPath("$.content[0].subscribedAt").isNotEmpty())
                .andExpect(jsonPath("$.page.size").value(20))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1))
                // ApiResponse로 감싸지 않음 (기존 내부 API 규칙)
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        System.out.println("[내부 구독자 목록 응답 예시] " + body);
    }

    // 2. 여러 명: 전체 목록(최근 구독순)과 페이지 나눔
    @Test
    void 구독자가_여러_명이면_최근_구독순으로_페이지를_나눈다() throws Exception {
        String[] members = new String[5];
        for (int i = 0; i < members.length; i++) {
            members[i] = UUID.randomUUID().toString();
            shopSubscriptionService.subscribe(shopUuid, members[i]);
        }

        // 한 페이지에 전체 (가장 나중에 구독한 회원이 먼저)
        mockMvc.perform(asService(get(URL, shopUuid).param("page", "0").param("size", "100")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(members[4]))
                .andExpect(jsonPath("$.content[4].subscriberUuid").value(members[0]))
                .andExpect(jsonPath("$.page.totalElements").value(5));

        // size=2 → 3페이지 (2, 2, 1명)
        mockMvc.perform(asService(get(URL, shopUuid).param("page", "0").param("size", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(members[4]))
                .andExpect(jsonPath("$.content[1].subscriberUuid").value(members[3]))
                .andExpect(jsonPath("$.page.size").value(2))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(5))
                .andExpect(jsonPath("$.page.totalPages").value(3));

        mockMvc.perform(asService(get(URL, shopUuid).param("page", "1").param("size", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(members[2]))
                .andExpect(jsonPath("$.content[1].subscriberUuid").value(members[1]))
                .andExpect(jsonPath("$.page.number").value(1));

        mockMvc.perform(asService(get(URL, shopUuid).param("page", "2").param("size", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(members[0]));

        // 마지막 페이지를 넘어가면 빈 목록 (오류 아님)
        mockMvc.perform(asService(get(URL, shopUuid).param("page", "3").param("size", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(5));
    }

    // 3. 구독자 없음 → 200 + 빈 배열
    @Test
    void 구독자가_없으면_빈_목록을_반환한다() throws Exception {
        mockMvc.perform(asService(get(URL, shopUuid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$.page.totalPages").value(0));
    }

    // 4. 없는 쇼핑몰 → 404 SHOP4040 (기존 공통 에러 형식)
    @Test
    void 없는_쇼핑몰이면_404_SHOP4040() throws Exception {
        String body = mockMvc.perform(asService(get(URL, UUID.randomUUID().toString())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("SHOP4040"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        System.out.println("[내부 구독자 목록 404 응답 예시] " + body);
    }

    // 5. 잘못된 page·size → 400
    @Test
    void 페이지_값이_범위를_벗어나면_400() throws Exception {
        String body = mockMvc.perform(asService(get(URL, shopUuid).param("page", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SHOP40013"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println("[내부 구독자 목록 400 응답 예시] " + body);

        mockMvc.perform(asService(get(URL, shopUuid).param("size", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SHOP40014"));
        mockMvc.perform(asService(get(URL, shopUuid).param("size", "101")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SHOP40014"));
        mockMvc.perform(asService(get(URL, shopUuid).param("size", "abc")))
                .andExpect(status().isBadRequest());

        // 경계값은 정상
        mockMvc.perform(asService(get(URL, shopUuid).param("page", "0").param("size", "1")))
                .andExpect(status().isOk());
        mockMvc.perform(asService(get(URL, shopUuid).param("size", "100")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size").value(100));
    }

    // 6. 구독 해지한 회원은 빠지고, 다시 구독하면 다시 포함
    @Test
    void 구독을_해지한_회원은_목록에서_빠진다() throws Exception {
        String stay = UUID.randomUUID().toString();
        String leave = UUID.randomUUID().toString();
        shopSubscriptionService.subscribe(shopUuid, stay);
        shopSubscriptionService.subscribe(shopUuid, leave);
        shopSubscriptionService.unsubscribe(shopUuid, leave);

        mockMvc.perform(asService(get(URL, shopUuid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[*].subscriberUuid", hasItem(stay)))
                .andExpect(jsonPath("$.content[*].subscriberUuid", not(hasItem(leave))))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        shopSubscriptionService.subscribe(shopUuid, leave);

        mockMvc.perform(asService(get(URL, shopUuid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(leave));
    }

    // 다른 쇼핑몰 구독자는 섞이지 않음
    @Test
    void 다른_쇼핑몰의_구독자는_포함하지_않는다() throws Exception {
        String otherShop = createActiveShop(UUID.randomUUID().toString());
        String mine = UUID.randomUUID().toString();
        String others = UUID.randomUUID().toString();
        shopSubscriptionService.subscribe(shopUuid, mine);
        shopSubscriptionService.subscribe(otherShop, others);

        mockMvc.perform(asService(get(URL, shopUuid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].subscriberUuid").value(mine));
    }

    // 7. 내부 토큰 없음 → 401
    @Test
    void 내부_토큰이_없으면_401() throws Exception {
        String body = mockMvc.perform(get(URL, shopUuid))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println("[내부 구독자 목록 401 응답 예시] " + body);
    }

    // 8. 잘못된 내부 토큰 → 401
    @Test
    void 내부_토큰이_잘못되면_401() throws Exception {
        // 형식이 아예 틀린 값
        mockMvc.perform(get(URL, shopUuid).header(INTERNAL_TOKEN, "invalid-token"))
                .andExpect(status().isUnauthorized());

        // 다른 비밀 키로 서명한 값
        InternalToken wrongKey = new InternalToken(
                "another-secret-not-shared-with-shop-0123456789", Clock.systemUTC(), Duration.ofSeconds(60));
        mockMvc.perform(get(URL, shopUuid).header(INTERNAL_TOKEN, wrongKey.sign(null, null)))
                .andExpect(status().isUnauthorized());

        // 계정 없이 서명한 뒤 계정 헤더를 끼워 넣은 값 (위조)
        mockMvc.perform(get(URL, shopUuid)
                        .header(ACCOUNT_ID, owner)
                        .header(USER_ROLE, "SELLER")
                        .header(INTERNAL_TOKEN, serviceToken.sign(null, null)))
                .andExpect(status().isUnauthorized());
    }

    // 9. 기존 판매자용 구독자 목록 API는 그대로 동작 (응답 형식·권한 확인 유지)
    @Test
    void 기존_판매자_구독자_목록_API는_그대로_동작한다() throws Exception {
        String member = UUID.randomUUID().toString();
        shopSubscriptionService.subscribe(shopUuid, member);

        mockMvc.perform(asGatewayUser(get("/api/v1/seller/shop/{shopUuid}/subscriptions", shopUuid), owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"))
                .andExpect(jsonPath("$.data.data.content[0].subscriberUuid").value(member))
                .andExpect(jsonPath("$.data.data.page.totalElements").value(1));

        // 관리자가 아니면 여전히 403
        mockMvc.perform(asGatewayUser(get("/api/v1/seller/shop/{shopUuid}/subscriptions", shopUuid),
                        UUID.randomUUID().toString()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4030"));

        // 로그인 없이는 401
        mockMvc.perform(asService(get("/api/v1/seller/shop/{shopUuid}/subscriptions", shopUuid)))
                .andExpect(status().isUnauthorized());
    }

    private String createActiveShop(String ownerUuid) {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "구독" + suffix, null, "sub-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), ownerUuid));
        return shop.getShopUuid();
    }

    // 다른 서비스의 FeignClient 호출과 같은 형태: 계정 헤더 없이 X-Internal-Token만
    private MockHttpServletRequestBuilder asService(MockHttpServletRequestBuilder request) {
        return request.header(INTERNAL_TOKEN, serviceToken.sign(null, null));
    }

    // Gateway를 거친 로그인 사용자 요청
    private MockHttpServletRequestBuilder asGatewayUser(MockHttpServletRequestBuilder request, String accountId) {
        return request.header(ACCOUNT_ID, accountId)
                .header(USER_ROLE, "SELLER")
                .header(INTERNAL_TOKEN, serviceToken.sign(accountId, "SELLER"));
    }
}
