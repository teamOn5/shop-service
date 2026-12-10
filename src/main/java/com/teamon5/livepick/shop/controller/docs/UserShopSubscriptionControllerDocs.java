package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.LOGIN_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;

@Tag(name = "User - Subscription", description = "사용자 쇼핑몰 구독 (로그인 필요)")
public interface UserShopSubscriptionControllerDocs {

    @Operation(summary = "USER-SHOP-01 내 구독 여부", description = "로그인 계정의 해당 쇼핑몰 구독 여부(isActive)와 구독·취소 일시입니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "X-Account-Id 누락·형식 오류 (COMMON4010)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> getMySubscription(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "USER-SHOP-02 구독",
            description = "이미 구독 중이면 현재 상태를 그대로 반환합니다 (최대 100개). ShopSubscribed 이벤트를 발행합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "구독 성공 또는 이미 구독 중"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 공개되지 않은 쇼핑몰 (SHOP4040)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "휴업 중 (SHOP40916), 구독 100개 초과 (SHOP40913)")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> subscribe(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "USER-SHOP-03 구독 취소",
            description = "구독 중이 아니면 현재 상태를 그대로 반환합니다. ShopUnsubscribed 이벤트를 발행합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "취소 성공 또는 이미 미구독"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> unsubscribe(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
