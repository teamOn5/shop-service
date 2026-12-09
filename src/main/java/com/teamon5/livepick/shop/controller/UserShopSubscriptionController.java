package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.UserShopSubscriptionControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 일반 사용자의 쇼핑몰 구독 API (구독 여부 조회, 구독, 구독 취소)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/{shopUuid}/subscription")
public class UserShopSubscriptionController implements UserShopSubscriptionControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌 (DB의 user_uuid 계열 컬럼 값과 같은 값)
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopSubscriptionService shopSubscriptionService;

    // USER-SHOP-01 현재 사용자의 해당 쇼핑몰 구독 여부 조회
    @GetMapping
    public ResponseEntity<ApiResponse<ShopSubscriptionResponse>> getMySubscription(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        return ApiResponses.ok(shopSubscriptionService.getMySubscription(shopUuid, userUuid));
    }

    // USER-SHOP-02 해당 쇼핑몰 구독 (이미 구독 중이면 현재 상태 그대로 응답)
    @PutMapping
    public ResponseEntity<ApiResponse<ShopSubscriptionResponse>> subscribe(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        return ApiResponses.ok(shopSubscriptionService.subscribe(shopUuid, userUuid));
    }

    // USER-SHOP-03 해당 쇼핑몰 구독 취소 (구독 중이 아니면 현재 상태 그대로 응답)
    @DeleteMapping
    public ResponseEntity<ApiResponse<ShopSubscriptionResponse>> unsubscribe(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        return ApiResponses.ok(shopSubscriptionService.unsubscribe(shopUuid, userUuid));
    }
}
