package com.teamon5.livepick.shop.controller;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 요청 본문 검증(@Valid)이 실제 Spring 컨텍스트에서 500이 아니라 400으로 동작하는지 확인
// @Valid를 Docs 인터페이스로 옮긴 Controller(판매자 쇼핑몰·공지)와 그대로 둔 Controller(내부·내 쇼핑몰·파일 업로드)를 모두 호출
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "shop.read-db.sync.enabled=false",
        "shop.read-db.sync.retry.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RequestBodyValidationSpringContextTest {

    private static final String ACCOUNT_ID = "X-Account-Id";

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

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ShopModel shop = shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
        shopService.changeStatusByAdmin(shop.getShopUuid(), ShopStatus.ACTIVE);
        shopUuid = shop.getShopUuid();
        owner = UUID.randomUUID().toString();
        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), owner));
    }

    @Test
    void Docs로_옮긴_Valid가_판매자_API_요청_본문을_검증한다() throws Exception {
        expect400(patch("/api/v1/seller/shop/{shopUuid}/operating-status", shopUuid), "{}");
        expect400(patch("/api/v1/seller/shop/{shopUuid}/customer-service", shopUuid), "{\"customerServiceEmail\":\"not-email\"}");
        expect400(patch("/api/v1/seller/shop/{shopUuid}/business-info", shopUuid), "{}");
        expect400(post("/api/v1/seller/shop/{shopUuid}/notices", shopUuid), "{\"noticeTitle\":\"\",\"noticeContent\":\"\"}");
    }

    @Test
    void 올바른_요청_본문은_통과한다() throws Exception {
        mockMvc.perform(withOwner(patch("/api/v1/seller/shop/{shopUuid}/operating-status", shopUuid), "{\"shopStatus\":\"INACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data.shopStatus").value("INACTIVE"));
        mockMvc.perform(withOwner(post("/api/v1/seller/shop/{shopUuid}/notices", shopUuid), "{\"noticeTitle\":\"공지\",\"noticeContent\":\"내용\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void 다른_Controller의_요청_본문_검증도_400이다() throws Exception {
        expect400(post("/api/v1/seller/shops/invitations/accept"), "{}");
        expect400(post("/api/v1/seller/shops"), "{}");
        expect400(post("/api/v1/seller/shops/media/upload-url"), "{}");
        mockMvc.perform(patch("/api/v1/internal/shops/{shopUuid}/status", shopUuid)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    private void expect400(MockHttpServletRequestBuilder request, String body) throws Exception {
        mockMvc.perform(withOwner(request, body))
                .andExpect(status().isBadRequest());
    }

    private MockHttpServletRequestBuilder withOwner(MockHttpServletRequestBuilder request, String body) {
        return request.header(ACCOUNT_ID, owner).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
