package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.request.ShopNoticeCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopNoticeUpdateRequest;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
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
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.NOTICE_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PAGE_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SELLER_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SIZE_DESC;

@Tag(name = "Seller - Notices", description = "판매자(OWNER·STAFF) 공지 관리 API")
public interface SellerShopNoticeControllerDocs {

    @Operation(summary = "SHOP-12 공지 목록 (판매자)", description = "고정 공지 먼저, 최근 등록순입니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)")
    })
    ResponseEntity<ApiResponse<SellerResponse<PagedModel<ShopNoticeResponse>>>> getNotices(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Parameter(description = PAGE_DESC) int page,
            @Parameter(description = SIZE_DESC) int size);

    @Operation(summary = "SHOP-13 공지 등록", description = "성공 시 201." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "등록 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "제목·내용 누락 (SHOP4002, SHOP4003)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> createNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"noticeTitle":"12월 배송 안내","noticeContent":"연말 택배 물량으로 배송이 1~2일 늦어질 수 있습니다.","isPinned":true}""")))
            ShopNoticeCreateRequest request);

    @Operation(summary = "SHOP-14 공지 상세 (판매자)", description = "공지 한 건을 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음 (SHOP4041)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> getNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-15 공지 수정", description = "보낸 항목만 바꿉니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음 (SHOP4041)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "삭제된 공지 (SHOP4091)")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> updateNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            ShopNoticeUpdateRequest request);

    @Operation(summary = "SHOP-16 공지 삭제", description = "sellerRole을 담기 위해 204 대신 200(data.data = null)으로 응답합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "삭제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 관리자가 아님 (SHOP4030)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음 (SHOP4041)")
    })
    ResponseEntity<ApiResponse<SellerResponse<Void>>> deleteNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
