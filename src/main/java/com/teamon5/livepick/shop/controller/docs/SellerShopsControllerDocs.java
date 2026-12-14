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

@Tag(name = "내 쇼핑몰", description = "쇼핑몰 개설 신청, 내 쇼핑몰 목록, 초대코드로 직원 참여 API")
public interface SellerShopsControllerDocs {

    @Operation(summary = "내 쇼핑몰 목록 조회",
            description = "내가 주인(OWNER)인 쇼핑몰과 직원(STAFF)으로 참여한 쇼핑몰을 나눠서 보여 줍니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인하지 않음",
                    content = @Content(examples = @ExampleObject(value = ERROR_401_LOGIN)))
    })
    ResponseEntity<ApiResponse<MyShopListResponse>> getMyShops(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 개설 신청",
            description = "새 쇼핑몰을 신청합니다. 신청한 회원이 쇼핑몰 주인(OWNER)이 되고, 관리자가 승인하기 전까지 승인 대기(PENDING) 상태입니다. "
                    + "한 회원은 쇼핑몰을 최대 3개까지 만들 수 있습니다. 로고·배너·사업자 서류는 파일 업로드 완료 때 받은 파일 ID를 넣습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "신청 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 입력, 사업자 정보 필수 항목 누락"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "파일 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 쓰는 쇼핑몰 주소, 이미 등록된 사업자번호, 쇼핑몰 3개 초과")
    })
    ResponseEntity<ApiResponse<ShopCreateResponse>> createShop(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"shopName":"모노아카이브","shopUrl":"mono-archive","shopDescription":"빈티지 소품",\
                    "customerServicePhone":"02-1234-5678","customerServiceEmail":"cs@mono.example","shopAddress":"서울시 성동구",\
                    "businessNumber":"123-45-67890","businessName":"모노아카이브","representativeName":"김모노",\
                    "businessAddress":"서울시 성동구","ecommerceLicenseNumber":"2026-서울성동-0001"}""")))
            ShopCreateRequest request);

    @Operation(summary = "쇼핑몰 URL 중복 확인", description = "쇼핑몰을 신청하기 전에 쇼핑몰 주소(URL)를 쓸 수 있는지 확인합니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "확인 성공 (사용 가능 여부 포함)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "쇼핑몰 주소를 보내지 않았거나 형식이 틀림")
    })
    ResponseEntity<ApiResponse<ShopUrlAvailabilityResponse>> checkShopUrl(
            @Parameter(name = "shop_url", description = "확인할 쇼핑몰 URL (예: mono-archive)", required = true) String shopUrl);

    @Operation(summary = "초대코드로 직원 참여하기",
            description = "쇼핑몰 주인에게 받은 초대코드로 그 쇼핑몰의 직원(STAFF)이 됩니다. 한 쇼핑몰은 최대 5명, 한 회원은 직원으로 최대 3개 쇼핑몰에 참여할 수 있습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "참여 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "유효하지 않은 초대코드"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 참여 중, 인원 5명이 다 참, 직원 참여 3개 초과, 정지된 쇼핑몰")
    })
    ResponseEntity<ApiResponse<InvitationAcceptResponse>> acceptInvitation(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"invitationCode\":\"A1B2C3D4\"}")))
            InvitationAcceptRequest request);
}
