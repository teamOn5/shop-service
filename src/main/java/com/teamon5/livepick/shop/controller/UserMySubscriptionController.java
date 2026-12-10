package com.teamon5.livepick.shop.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.controller.docs.UserMySubscriptionControllerDocs;
import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 추가: 내 구독 쇼핑몰 목록 API (프론트 mySubscriptionApi가 쓰는 경로)
// 기존 구독 API(/api/v1/shop/{shopUuid}/subscription)는 그대로 두고 목록만 따로 추가
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/subscriptions")
public class UserMySubscriptionController implements UserMySubscriptionControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopSubscriptionService shopSubscriptionService;

    // USER-SHOP-04 내 구독 쇼핑몰 목록 (최근 구독순, 최대 100개)
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<MySubscribedShopResponse>>> getMySubscribedShops(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        return ApiResponses.ok(shopSubscriptionService.getMySubscribedShops(userUuid));
    }
}
