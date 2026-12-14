package com.teamon5.livepick.shop.controller.docs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

@Tag(name = "판매자 공지 관리", description = "쇼핑몰 공지를 등록·수정·삭제하는 API")
public interface SellerShopNoticeControllerDocs {

    @Operation(summary = "공지 목록 조회", description = "고정한 공지가 먼저, 그다음 최근 등록순으로 보여 줍니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님")
    })
    ResponseEntity<ApiResponse<SellerResponse<PagedModel<ShopNoticeResponse>>>> getNotices(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            // [수정 2026-12-10] 페이지 검증은 여기 한 곳에만 선언 (구현 Controller에 다시 쓰면 HV000151)
            @Parameter(description = PAGE_DESC) @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @Parameter(description = SIZE_DESC)
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size);

    @Operation(summary = "공지 등록", description = "새 공지를 등록합니다. 성공하면 201을 돌려줍니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "등록 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "제목·내용 누락"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> createNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"noticeTitle":"12월 배송 안내","noticeContent":"연말 택배 물량으로 배송이 1~2일 늦어질 수 있습니다.","isPinned":true}""")))
            @Valid ShopNoticeCreateRequest request);

    @Operation(summary = "공지 상세 조회", description = "공지 한 건을 조회합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> getNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "공지 수정", description = "보낸 항목만 바꾸고, 보내지 않은 항목은 그대로 둡니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "삭제된 공지")
    })
    ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> updateNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Valid ShopNoticeUpdateRequest request);

    @Operation(summary = "공지 삭제", description = "공지를 삭제합니다. 요청한 사람의 역할(sellerRole)을 함께 알려 주기 위해 204 대신 200으로 응답합니다." + SELLER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "삭제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "이 쇼핑몰의 주인·직원이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "공지 없음")
    })
    ResponseEntity<ApiResponse<SellerResponse<Void>>> deleteNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
