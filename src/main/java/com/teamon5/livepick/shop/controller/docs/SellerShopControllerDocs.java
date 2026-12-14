package com.teamon5.livepick.shop.controller.docs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

@Tag(name = "판매자 쇼핑몰 관리", description = "내 쇼핑몰의 정보·영업 상태·사업자 정보·고객센터·구독자를 관리하는 API")
public interface SellerShopControllerDocs {

    @Operation(summary = "쇼핑몰 대시보드 조회", description = "판매자 첫 화면에 필요한 쇼핑몰 정보, 구독자 수, 공지 수, 최근 공지를 한 번에 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인하지 않음",
                    content = @Content(examples = @ExampleObject(value = ERROR_401_LOGIN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_NOT_ADMIN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopDashboardResponse>>> getDashboard(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 정보 조회",
            description = "승인 대기·정지 상태여도 내 쇼핑몰 정보를 볼 수 있습니다. 로고·배너 주소는 잠시 뒤 만료되므로 화면에서 바로 사용합니다." + SELLER_AUTH)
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
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인하지 않음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> getShop(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "쇼핑몰 정보 수정",
            description = "보낸 항목만 바꾸고, 보내지 않은 항목은 그대로 둡니다. "
                    + "로고·배너는 파일 업로드 완료 때 받은 파일 ID를 넣습니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 입력, 빈 쇼핑몰 이름, 로고·배너가 아닌 파일"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 또는 파일 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 쓰는 쇼핑몰 주소, 삭제된 쇼핑몰")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> updateShop(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"shopName":"모노아카이브","shopDescription":"빈티지 소품 편집숍","shopUrl":"mono-archive","logoMediaId":"m-123"}""")))
            @Valid ShopUpdateRequest request);

    @Operation(summary = "영업 상태 변경",
            description = "영업(ACTIVE)과 휴업(INACTIVE) 사이에서만 바꿀 수 있습니다. 승인 대기·정지 중에는 바꿀 수 없습니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "변경 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "ACTIVE·INACTIVE가 아닌 값"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "승인 대기·정지 중이라 바꿀 수 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopResponse>>> changeOperatingStatus(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "{\"shopStatus\":\"INACTIVE\"}")))
            @Valid ShopOperatingStatusRequest request);

    @Operation(summary = "사업자 정보 조회", description = "사업자 정보와 인증 상태(심사 중 PENDING, 인증 완료 VERIFIED, 반려 REJECTED), 반려 사유를 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음, 사업자 정보 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> getBusinessInfo(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "사업자 정보 수정", description = "사업자 정보를 수정합니다. 이미 인증 완료된 정보는 수정할 수 없습니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "필수 항목 누락, 형식 오류"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 인증 완료됨, 이미 등록된 사업자번호")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> updateBusinessInfo(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Valid ShopBusinessInfoUpdateRequest request);

    @Operation(summary = "사업자 정보 인증 요청", description = "관리자에게 사업자 인증을 요청합니다. 요청 후 상태는 심사 중(PENDING)이 되고, 관리자가 승인하거나 반려합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "요청 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "필수 항목 누락"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "사업자 정보 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 인증 완료됨")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopBusinessInfoResponse>>> requestVerification(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "고객센터 정보 조회", description = "고객센터 전화번호·이메일·주소를 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopCustomerServiceResponse>>> getCustomerService(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "고객센터 정보 수정", description = "보낸 항목만 바꾸고, 보내지 않은 항목은 그대로 둡니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "형식 오류"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopCustomerServiceResponse>>> updateCustomerService(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Valid ShopCustomerServiceUpdateRequest request);

    @Operation(summary = "구독자 목록 조회", description = "내 쇼핑몰을 구독한 회원을 최근 구독순으로 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 값 오류"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님")
    })
    ResponseEntity<ApiResponse<SellerResponse<PagedModel<ShopSubscriberResponse>>>> getSubscribers(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            // [수정 2026-12-10] 페이지 검증은 여기 한 곳에만 선언 (구현 Controller에 다시 쓰면 HV000151)
            @Parameter(description = PAGE_DESC) @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @Parameter(description = SIZE_DESC)
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size);
}
