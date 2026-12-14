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

@Tag(name = "쇼핑몰 구독", description = "회원이 쇼핑몰을 구독·구독 취소하고 내 구독 목록을 보는 API")
public interface UserShopSubscriptionControllerDocs {

    @Operation(summary = "구독 여부 확인", description = "내가 이 쇼핑몰을 구독 중인지(isActive)와 구독·취소한 날짜를 알려 줍니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인하지 않음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> getMySubscription(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 구독하기",
            description = "쇼핑몰을 구독합니다. 이미 구독 중이면 그대로 둡니다. 구독은 한 회원당 최대 100개입니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "구독 성공 또는 이미 구독 중"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 볼 수 없는 쇼핑몰"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "휴업 중인 쇼핑몰, 구독 100개 초과")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> subscribe(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 구독 취소하기",
            description = "쇼핑몰 구독을 취소합니다. 구독 중이 아니면 그대로 둡니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "취소 성공 또는 이미 구독하지 않음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음")
    })
    ResponseEntity<ApiResponse<ShopSubscriptionResponse>> unsubscribe(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
