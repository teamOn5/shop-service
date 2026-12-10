package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopDashboardResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_401_LOGIN;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_403_NOT_ADMIN;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_404_SHOP;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PAGE_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SELLER_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SIZE_DESC;

@Tag(name = "Seller - Shop", description = "판매자(OWNER·STAFF) 쇼핑몰 관리 API (/api/v1/seller/shop/{shopUuid})")
public interface SellerShopControllerDocs {

    @Operation(summary = "SHOP-01 대시보드 조회", description = "쇼핑몰 정보, 구독자 수, 공지 수, 최근 공지를 한 번에 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "X-Account-Id 누락·형식 오류 (COMMON4010)",
                    content = @Content(examples = @ExampleObject(value = ERROR_401_LOGIN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_NOT_ADMIN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopDashboardResponse>>> getDashboard(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-02 쇼핑몰 정보 조회 (판매자)",
            description = "승인 대기·정지 상태도 포함해 쇼핑몰 정보를 조회합니다. 로고·배너는 일정 시간 뒤 만료되는 임시 URL입니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공",
                    content = @Content(examples = @ExampleObject(value = """
                            {"status":200,"code":"COMMON2000","message":"요청이 성공했습니다.","data":{"sellerRole":"STAFF",\
                            "data":{"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01","shopName":"모노아카이브",\
                            "shopDescription":"빈티지 소품","shopUrl":"mono-archive","shopStatus":"ACTIVE",\
                            "customerServicePhone":"02-1234-5678","customerServiceEmail":"cs@mono.example",\
                            "shopAddress":"서울시 성동구","logoUrl":null,"bannerUrl":null,\
                            "createdAt":"2026-12-01T10:00:00","updatedAt":"2026-12-08T15:30:00"}},\
                            "errors":null,"timestamp":"2026-12-09T09:00:00.000Z"}"""))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "X-Account-Id 누락·형식 오류 (COMMON4010)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> getShop(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-03 쇼핑몰 정보 수정",
            description = "보낸 항목만 바꿉니다 (null은 기존 값 유지). 로고·배너는 업로드 완료한 mediaId를 넣습니다. "
                    + "변경되면 ShopUpdated 이벤트를 발행하고 Read DB에 반영됩니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 형식 오류 (COMMON4000), 이름 공백 (SHOP4000), 파일 용도 불일치 (SHOP4007)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰·파일 없음 (SHOP4040, SHOP4043)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "URL 중복 (SHOP4097), 삭제된 쇼핑몰 (SHOP4090)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> updateShop(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"shopName":"모노아카이브","shopDescription":"빈티지 소품 편집숍","shopUrl":"mono-archive","logoMediaId":"m-123"}""")))
            ShopUpdateRequest request);

    @Operation(summary = "SHOP-04 영업 상태 변경",
            description = "영업(ACTIVE) ↔ 휴업(INACTIVE)만 바꿀 수 있습니다. 승인 대기·정지 상태에서는 409입니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "변경 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "ACTIVE·INACTIVE 외의 값 (SHOP4001)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "변경할 수 없는 상태 (SHOP4092)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> changeOperatingStatus(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"shopStatus\":\"INACTIVE\"}")))
            ShopOperatingStatusRequest request);

    @Operation(summary = "SHOP-05 사업자 정보 조회 (판매자)", description = "인증 상태(PENDING/VERIFIED/REJECTED)와 반려 사유를 포함합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040), 사업자 정보 없음 (SHOP4045)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> getBusinessInfo(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-06 사업자 정보 수정", description = "인증 완료된 정보는 수정할 수 없습니다 (409)." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "필수 항목 누락 (SHOP4004), 형식 오류 (COMMON4000)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 인증됨 (SHOP4094), 사업자번호 중복 (SHOP4098)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> updateBusinessInfo(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            ShopBusinessInfoUpdateRequest request);

    @Operation(summary = "SHOP-07 사업자 정보 인증 요청", description = "인증 상태를 PENDING으로 바꿉니다. 결과는 관리자가 내부 API로 반영합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "요청 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "필수 항목 누락 (SHOP4004)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "사업자 정보 없음 (SHOP4045)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 인증됨 (SHOP4094)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> requestVerification(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-10 고객센터 정보 조회", description = "고객센터 전화·이메일·주소를 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopCustomerServiceResponse>>> getCustomerService(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-11 고객센터 정보 수정", description = "보낸 항목만 바꿉니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "형식 오류 (COMMON4000)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopCustomerServiceResponse>>> updateCustomerService(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            ShopCustomerServiceUpdateRequest request);

    @Operation(summary = "SHOP-22 구독자 목록 조회", description = "쇼핑몰 구독자를 최근 구독순으로 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 값 오류 (COMMON4000)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)")
    })
    ResponseEntity<ApiResponse<SellerResponse<PagedModel<ShopSubscriberResponse>>>> getSubscribers(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Parameter(description = PAGE_DESC) int page,
            @Parameter(description = SIZE_DESC) int size);
}
