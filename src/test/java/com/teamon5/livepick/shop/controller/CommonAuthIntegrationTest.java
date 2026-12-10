package com.teamon5.livepick.shop.controller;

import com.msa.common.auth.internal.InternalToken;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// common-auth(0.3.0)를 운영 목표 설정(ENFORCE)으로 켜고 실제 필터 체인을 거쳐 확인
// - Gateway가 하는 것처럼 X-Account-Id·X-User-Role·X-Internal-Token(HMAC)을 붙여 요청
// - 쇼핑몰 OWNER/STAFF 권한은 common-auth 통과 뒤 Shop 서비스 로직이 그대로 판단
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false",
        "common.auth.internal-token.mode=ENFORCE",
        "common.auth.internal-token.secret=" + CommonAuthIntegrationTest.SECRET
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CommonAuthIntegrationTest {

    // 테스트 전용 값 (32바이트 이상). 실제 INTERNAL_TOKEN_SECRET과 무관
    static final String SECRET = "shop-common-auth-test-secret-0123456789";

    private static final String ACCOUNT_ID = "X-Account-Id";
    private static final String USER_ROLE = "X-User-Role";
    private static final String INTERNAL_TOKEN = "X-Internal-Token";

    private final InternalToken gatewayToken = new InternalToken(SECRET, Clock.systemUTC(), Duration.ofSeconds(60));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopAdminRepository shopAdminRepository;

    @Autowired
    private ShopService shopService;

    private String shopUuid;
    private String owner;
    private String staff;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopUuid = shop.getShopUuid();
        owner = UUID.randomUUID().toString();
        staff = UUID.randomUUID().toString();
        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), owner));
        shopAdminRepository.save(ShopAdminModel.joinAsStaff(shop.getShopId(), staff));
    }

    // ── 인증 없는 요청 ──

    @Test
    void Gateway_서명이_있으면_비로그인으로_공개_조회가_된다() throws Exception {
        mockMvc.perform(viaGateway(get("/api/v1/shop/{shopUuid}", shopUuid), null, null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.shopUuid").value(shopUuid));
    }

    @Test
    void 비로그인으로_로그인_필요_API를_호출하면_401() throws Exception {
        mockMvc.perform(viaGateway(get("/api/v1/shop/subscriptions/me"), null, null))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"));

        mockMvc.perform(viaGateway(get("/api/v1/seller/shop/{shopUuid}", shopUuid), null, null))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void Gateway를_거치지_않은_요청은_공개_API라도_401() throws Exception {
        mockMvc.perform(get("/api/v1/shop/{shopUuid}", shopUuid))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"));
    }

    // ── 인증된 요청 ──

    @Test
    void 로그인_사용자는_내_구독_목록을_조회한다() throws Exception {
        String member = UUID.randomUUID().toString();
        mockMvc.perform(viaGateway(get("/api/v1/shop/subscriptions/me"), member, "MEMBER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void 서명_후_계정_헤더를_바꾸면_위조로_보고_401() throws Exception {
        String attacker = UUID.randomUUID().toString();
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid)
                        .header(ACCOUNT_ID, owner)
                        .header(USER_ROLE, "SELLER")
                        .header(INTERNAL_TOKEN, gatewayToken.sign(attacker, "SELLER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 만료된_서명은_401() throws Exception {
        Clock twoMinutesAgo = Clock.fixed(Instant.now().minusSeconds(120), ZoneOffset.UTC);
        String expired = new InternalToken(SECRET, twoMinutesAgo, Duration.ofSeconds(60)).sign(owner, "SELLER");
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid)
                        .header(ACCOUNT_ID, owner)
                        .header(USER_ROLE, "SELLER")
                        .header(INTERNAL_TOKEN, expired))
                .andExpect(status().isUnauthorized());
    }

    // ── OWNER / STAFF (Shop 업무 권한) ──

    @Test
    void OWNER와_STAFF는_판매자_조회가_되고_sellerRole이_구분된다() throws Exception {
        mockMvc.perform(viaGateway(get("/api/v1/seller/shop/{shopUuid}", shopUuid), owner, "SELLER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"));

        mockMvc.perform(viaGateway(get("/api/v1/seller/shop/{shopUuid}", shopUuid), staff, "SELLER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("STAFF"));
    }

    @Test
    void STAFF는_OWNER_전용_API에서_403_관리자가_아니면_403() throws Exception {
        mockMvc.perform(viaGateway(get("/api/v1/seller/shop/{shopUuid}/members", shopUuid), staff, "SELLER"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4031"));

        String stranger = UUID.randomUUID().toString();
        mockMvc.perform(viaGateway(get("/api/v1/seller/shop/{shopUuid}", shopUuid), stranger, "SELLER"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4030"));
    }

    // ── 내부 API (서비스 간 호출) ──

    @Test
    void 내부_API는_서비스_서명이_있으면_계정_헤더_없이_호출된다() throws Exception {
        mockMvc.perform(viaGateway(
                        get("/api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions", shopUuid, staff),
                        null, null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopRole").value("STAFF"));
    }

    @Test
    void 내부_API를_서명_없이_호출하면_401() throws Exception {
        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}", shopUuid))
                .andExpect(status().isUnauthorized());
    }

    // ── Swagger·헬스체크는 검사 제외 ──

    @Test
    void Swagger_문서와_헬스체크는_서명_없이_열린다() throws Exception {
        mockMvc.perform(get("/api/shop/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/shop/subscriptions/me']").exists());
    }

    // Gateway(AccessIdentityGatewayFilter)와 같은 방식: 계정 헤더 + 서명. 비로그인도 빈 값으로 서명
    private MockHttpServletRequestBuilder viaGateway(MockHttpServletRequestBuilder request, String accountId, String role) {
        if (accountId != null) {
            request.header(ACCOUNT_ID, accountId).header(USER_ROLE, role);
        }
        return request.header(INTERNAL_TOKEN, gatewayToken.sign(accountId, role));
    }
}
