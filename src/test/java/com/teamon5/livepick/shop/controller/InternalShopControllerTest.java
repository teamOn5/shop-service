package com.teamon5.livepick.shop.controller;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.service.ShopAdminService;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 다른 서비스가 호출하는 내부 API (성공 응답은 ApiResponse로 감싸지 않음)
class InternalShopControllerTest {

    private static final String SHOP_UUID = "shop-uuid-1";
    private static final String USER_UUID = "user-uuid-1";

    private ShopService shopService;
    private ShopAdminService shopAdminService;
    private ShopSubscriptionService shopSubscriptionService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        shopService = mock(ShopService.class);
        shopAdminService = mock(ShopAdminService.class);
        shopSubscriptionService = mock(ShopSubscriptionService.class);

        InternalShopController controller = new InternalShopController(
                shopService,
                shopAdminService,
                mock(ShopBusinessInfoService.class),
                // [추가 2026-12-10] 구독자 목록 내부 API용 Service
                shopSubscriptionService
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 쇼핑몰_조회는_본문만_반환한다() throws Exception {
        when(shopService.getShopForInternal(SHOP_UUID))
                .thenReturn(new InternalShopResponse(SHOP_UUID, "모노아카이브", ShopStatus.ACTIVE));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}", SHOP_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopUuid").value(SHOP_UUID))
                .andExpect(jsonPath("$.shopStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void 관리자면_권한을_shopRole로_반환한다() throws Exception {
        when(shopAdminService.getSellerRole(SHOP_UUID, USER_UUID)).thenReturn(ShopAdminRole.STAFF);

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions", SHOP_UUID, USER_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopRole").value("STAFF"));
    }

    @Test
    void 관리자가_아니면_403으로_응답한다() throws Exception {
        when(shopAdminService.getSellerRole(SHOP_UUID, USER_UUID))
                .thenThrow(new BusinessException(ShopErrorCode.NOT_SHOP_ADMIN));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions", SHOP_UUID, USER_UUID))
                .andExpect(status().isForbidden());
    }

    @Test
    void 쇼핑몰이_없으면_권한_조회는_404로_응답한다() throws Exception {
        when(shopAdminService.getSellerRole(SHOP_UUID, USER_UUID))
                .thenThrow(new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions", SHOP_UUID, USER_UUID))
                .andExpect(status().isNotFound());
    }

    @Test
    void 관리자_목록을_반환한다() throws Exception {
        when(shopAdminService.getOperators(SHOP_UUID)).thenReturn(List.of(
                new ShopOperatorResponse(1L, 10L, SHOP_UUID, "owner-uuid", ShopAdminRole.OWNER),
                new ShopOperatorResponse(2L, 10L, SHOP_UUID, "staff-uuid", ShopAdminRole.STAFF)
        ));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/operators", SHOP_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].shopAdminId").value(1))
                .andExpect(jsonPath("$[0].accountId").value("owner-uuid"))
                .andExpect(jsonPath("$[0].adminRole").value("OWNER"))
                .andExpect(jsonPath("$[1].adminRole").value("STAFF"));
    }

    // [추가 2026-12-10] 구독자 목록: shopUuid·page·size를 그대로 넘기고, 판매자 권한 확인은 하지 않음
    @Test
    void 구독자_목록은_요청값을_그대로_넘기고_권한_확인_없이_본문만_반환한다() throws Exception {
        when(shopSubscriptionService.getSubscribers(SHOP_UUID, 2, 30)).thenReturn(new PageImpl<>(
                List.of(new ShopSubscriberResponse("member-uuid", LocalDateTime.of(2026, 12, 10, 14, 30))),
                PageRequest.of(2, 30), 61));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/subscribers", SHOP_UUID)
                        .param("page", "2").param("size", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].subscriberUuid").value("member-uuid"))
                .andExpect(jsonPath("$.content[0].subscribedAt").value("2026-12-10T14:30:00"))
                .andExpect(jsonPath("$.page.size").value(30))
                .andExpect(jsonPath("$.page.number").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(61))
                .andExpect(jsonPath("$.page.totalPages").value(3))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(shopAdminService, never()).getSellerRole(any(), any());
    }

    @Test
    void 구독자_목록은_page_size가_없으면_0과_20을_쓴다() throws Exception {
        when(shopSubscriptionService.getSubscribers(SHOP_UUID, 0, 20)).thenReturn(Page.empty(PageRequest.of(0, 20)));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/subscribers", SHOP_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.size").value(20));

        verify(shopSubscriptionService).getSubscribers(SHOP_UUID, 0, 20);
    }

    @Test
    void 구독자_목록에서_쇼핑몰이_없으면_404로_응답한다() throws Exception {
        when(shopSubscriptionService.getSubscribers(SHOP_UUID, 0, 20))
                .thenThrow(new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));

        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/subscribers", SHOP_UUID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SHOP4040"));
    }

    @Test
    void 관리자_상태_변경에_상태가_없으면_400으로_응답한다() throws Exception {
        mockMvc.perform(patch("/api/v1/internal/shops/{shopUuid}/status", SHOP_UUID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(shopService, never()).changeStatusByAdmin(any(), any());
    }

    @Test
    void 관리자가_쇼핑몰을_승인한다() throws Exception {
        when(shopService.changeStatusByAdmin(SHOP_UUID, ShopStatus.ACTIVE))
                .thenReturn(new InternalShopResponse(SHOP_UUID, "모노아카이브", ShopStatus.ACTIVE));

        mockMvc.perform(patch("/api/v1/internal/shops/{shopUuid}/status", SHOP_UUID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shopStatus\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopStatus").value("ACTIVE"));
    }
}
