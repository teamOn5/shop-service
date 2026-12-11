package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import com.teamon5.livepick.shop.service.ShopListReadService;
import com.teamon5.livepick.shop.service.ShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 페이지 번호·크기를 받는 API 4개를 실제 Spring 컨텍스트(필터·메서드 검증 포함)로 호출
// 회귀 방지: Docs 인터페이스와 Controller에 검증 어노테이션을 둘 다 두면 HV000151로 모든 요청이 500이 됐음
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PagedApiSpringContextTest {

    private static final String ACCOUNT_ID = "X-Account-Id";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopAdminRepository shopAdminRepository;

    @Autowired
    private ShopService shopService;

    // 목록 API의 MongoDB 조회만 대신함 (검증·컨트롤러·응답 변환은 실제로 동작)
    @MockitoBean
    private ShopListReadService shopListReadService;

    private String shopUuid;
    private String owner;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopUuid = shop.getShopUuid();
        owner = UUID.randomUUID().toString();
        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), owner));
        when(shopListReadService.getShopListReads(any(), any(), anyInt(), anyInt())).thenReturn(Page.empty());
    }

    @Test
    void 쇼핑몰_목록() throws Exception {
        mockMvc.perform(get("/api/v1/shop/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
        mockMvc.perform(get("/api/v1/shop/list").param("page", "1").param("size", "100").param("shopStatus", "ACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    void 사용자_공지_목록() throws Exception {
        mockMvc.perform(get("/api/v1/shop/{shopUuid}/notices", shopUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    void 판매자_구독자_목록() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/subscriptions", shopUuid).header(ACCOUNT_ID, owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"))
                .andExpect(jsonPath("$.data.data.content").isArray());
    }

    @Test
    void 판매자_공지_목록() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/notices", shopUuid).header(ACCOUNT_ID, owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data.content").isArray());
    }

    @Test
    void 페이지_값이_범위를_벗어나면_400() throws Exception {
        mockMvc.perform(get("/api/v1/shop/list").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/shop/{shopUuid}/notices", shopUuid).param("size", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/subscriptions", shopUuid).header(ACCOUNT_ID, owner).param("size", "101"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/notices", shopUuid).header(ACCOUNT_ID, owner).param("page", "-1"))
                .andExpect(status().isBadRequest());
    }
}
