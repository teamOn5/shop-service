package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.request.InvitationAcceptRequest;
import com.teamon5.livepick.shop.dto.request.ShopCreateRequest;
import com.teamon5.livepick.shop.dto.response.InvitationAcceptResponse;
import com.teamon5.livepick.shop.dto.response.MyShopListResponse;
import com.teamon5.livepick.shop.dto.response.ShopCreateResponse;
import com.teamon5.livepick.shop.dto.response.ShopUrlAvailabilityResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_401_LOGIN;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.LOGIN_AUTH;

@Tag(name = "Seller - My Shops", description = "특정 쇼핑몰에 속하지 않는 판매자 API (/api/v1/seller/shops). 응답에 sellerRole 없음")
public interface SellerShopsControllerDocs {

    @Operation(summary = "내 쇼핑몰 목록",
            description = "로그인 계정이 OWNER로 운영 중인 쇼핑몰과 STAFF로 참여 중인 쇼핑몰을 나눠서 반환합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "X-Account-Id 누락·형식 오류 (COMMON4010)",
                    content = @Content(examples = @ExampleObject(value = ERROR_401_LOGIN)))
    })
    ResponseEntity<ApiResponse<MyShopListResponse>> getMyShops(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 개설 신청",
            description = "요청한 계정이 OWNER가 되고 승인 대기(PENDING)로 생성됩니다 (오너로 최대 3개). "
                    + "로고·배너·사업자 서류는 업로드 완료한 mediaId를 넣습니다. ShopCreated 이벤트를 발행합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "신청 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 형식 오류 (COMMON4000), 사업자 필수 항목 누락 (SHOP4004)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파일 없음 (SHOP4043)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "URL 중복 (SHOP4097), 사업자번호 중복 (SHOP4098), 오너 쇼핑몰 3개 초과 (SHOP40911)")
    })
    ResponseEntity<ApiResponse<ShopCreateResponse>> createShop(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"shopName":"모노아카이브","shopUrl":"mono-archive","shopDescription":"빈티지 소품",\
                    "customerServicePhone":"02-1234-5678","customerServiceEmail":"cs@mono.example","shopAddress":"서울시 성동구",\
                    "businessNumber":"123-45-67890","businessName":"모노아카이브","representativeName":"김모노",\
                    "businessAddress":"서울시 성동구","ecommerceLicenseNumber":"2026-서울성동-0001"}""")))
            ShopCreateRequest request);

    @Operation(summary = "쇼핑몰 URL 중복 확인", description = "개설 신청 전 URL 사용 가능 여부를 확인합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "확인 성공 (사용 가능 여부 포함)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "shop_url 누락·형식 오류 (COMMON4000)")
    })
    ResponseEntity<ApiResponse<ShopUrlAvailabilityResponse>> checkShopUrl(
            @Parameter(name = "shop_url", description = "확인할 쇼핑몰 URL (예: mono-archive)", required = true) String shopUrl);

    @Operation(summary = "SHOP-20 초대코드로 직원 참여",
            description = "오너에게 받은 초대코드로 해당 쇼핑몰에 STAFF로 참여합니다 (구성원 최대 5명, 직원으로 최대 3개 쇼핑몰)." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "참여 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "유효하지 않은 초대코드 (SHOP4046)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 참여 중 (SHOP4099), 구성원 가득 참 (SHOP40910), 직원 참여 3개 초과 (SHOP40912), 정지된 쇼핑몰 (SHOP40914)")
    })
    ResponseEntity<ApiResponse<InvitationAcceptResponse>> acceptInvitation(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"invitationCode\":\"A1B2C3D4\"}")))
            InvitationAcceptRequest request);
}
