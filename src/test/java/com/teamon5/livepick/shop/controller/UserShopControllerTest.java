package com.teamon5.livepick.shop.controller;

import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.VerificationStatus;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import com.teamon5.livepick.shop.service.ShopNoticeService;
import com.teamon5.livepick.shop.service.ShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 사용자 화면용 사업자 정보 조회 API
class UserShopControllerTest {

    private static final String SHOP_UUID = "shop-uuid-1";
    private static final String BUSINESS_INFO_URL = "/api/v1/shop/{shopUuid}/business-info";

    private ShopBusinessInfoService shopBusinessInfoService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        shopBusinessInfoService = mock(ShopBusinessInfoService.class);

        UserShopController userShopController = new UserShopController(
                mock(ShopService.class),
                mock(ShopNoticeService.class),
                shopBusinessInfoService
        );

        mockMvc = MockMvcBuilders.standaloneSetup(userShopController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 로그인_없이_인증_완료된_사업자_정보를_조회한다() throws Exception {
        ShopPublicBusinessInfoResponse response = new ShopPublicBusinessInfoResponse(
                SHOP_UUID,
                "123-45-67890",
                "모노아카이브",
                "김모노",
                "서울시 성동구 연무장길 1",
                "2026-서울성동-0001",
                VerificationStatus.VERIFIED,
                LocalDateTime.of(2026, 11, 1, 10, 0)
        );
        when(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID)).thenReturn(response);

        mockMvc.perform(get(BUSINESS_INFO_URL, SHOP_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.shopUuid").value(SHOP_UUID))
                .andExpect(jsonPath("$.data.businessName").value("모노아카이브"))
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"))
                .andExpect(jsonPath("$.data.businessCertificateUrl").doesNotExist())
                .andExpect(jsonPath("$.data.salesLicenseUrl").doesNotExist())
                .andExpect(jsonPath("$.data.rejectionReason").doesNotExist())
                .andExpect(jsonPath("$.data.rejectedAt").doesNotExist());
    }

    @Test
    void 공개할_사업자_정보가_없으면_data를_null로_응답한다() throws Exception {
        when(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID)).thenReturn(null);

        mockMvc.perform(get(BUSINESS_INFO_URL, SHOP_UUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void 공개되지_않는_쇼핑몰이면_404로_응답한다() throws Exception {
        when(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID))
                .thenThrow(new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));

        mockMvc.perform(get(BUSINESS_INFO_URL, SHOP_UUID))
                .andExpect(status().isNotFound());
    }
}
