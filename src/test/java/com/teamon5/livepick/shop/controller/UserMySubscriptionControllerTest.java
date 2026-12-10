package com.teamon5.livepick.shop.controller;

import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import com.teamon5.livepick.shop.exception.ShopWebExceptionHandler;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// USER-SHOP-04 내 구독 쇼핑몰 목록 API (경로·인증 헤더·응답 형식)
class UserMySubscriptionControllerTest {

    private static final String URL = "/api/v1/shop/subscriptions/me";
    private static final String ACCOUNT_ID = "11111111-1111-1111-1111-111111111111";

    private ShopSubscriptionService shopSubscriptionService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        shopSubscriptionService = mock(ShopSubscriptionService.class);

        mockMvc = MockMvcBuilders.standaloneSetup(new UserMySubscriptionController(shopSubscriptionService))
                .setControllerAdvice(new ShopWebExceptionHandler(), new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 로그인_계정의_구독_목록을_ApiResponse로_응답한다() throws Exception {
        when(shopSubscriptionService.getMySubscribedShops(ACCOUNT_ID)).thenReturn(List.of(
                new MySubscribedShopResponse("shop-1", "모노아카이브", "소개", null, ShopStatus.ACTIVE, 3L,
                        LocalDateTime.of(2026, 12, 1, 10, 0))));

        mockMvc.perform(get(URL).header("X-Account-Id", ACCOUNT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].shopUuid").value("shop-1"))
                .andExpect(jsonPath("$.data[0].shopName").value("모노아카이브"))
                .andExpect(jsonPath("$.data[0].shopStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data[0].subscriberCount").value(3));
    }

    @Test
    void 계정_헤더가_없으면_400으로_응답한다() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isBadRequest());
    }
}
