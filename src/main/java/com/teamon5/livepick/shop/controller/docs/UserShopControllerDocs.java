package com.teamon5.livepick.shop.controller.docs;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_404_SHOP;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.NOTICE_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PAGE_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PUBLIC_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SIZE_DESC;

@Tag(name = "쇼핑몰 정보", description = "쇼핑몰 정보·사업자 정보·공지를 보는 공개 API")
public interface UserShopControllerDocs {

    @Operation(summary = "쇼핑몰 정보 조회", description = "고객센터 정보를 포함한 쇼핑몰 정보를 조회합니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 볼 수 없는 쇼핑몰",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ApiResponse<ShopResponse>> getShop(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "사업자 정보 조회",
            description = "인증 완료된 사업자 정보만 보여 줍니다. 등록 전이거나 심사 중·반려 상태면 data가 비어(null) 있습니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공 (data가 비어 있을 수 있음)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 볼 수 없는 쇼핑몰")
    })
    ResponseEntity<ApiResponse<ShopPublicBusinessInfoResponse>> getBusinessInfo(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "공지 목록 조회", description = "고정한 공지가 먼저, 그다음 최근 등록순으로 보여 줍니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 값 오류"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 볼 수 없는 쇼핑몰")
    })
    ResponseEntity<ApiResponse<PagedModel<ShopNoticeResponse>>> getNotices(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            // [수정 2026-12-10] 페이지 검증은 여기 한 곳에만 선언 (구현 Controller에 다시 쓰면 HV000151)
            @Parameter(description = PAGE_DESC) @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @Parameter(description = SIZE_DESC)
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size);

    @Operation(summary = "공지 상세 조회", description = "공지 한 건을 조회합니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰 또는 공지 없음")
    })
    ResponseEntity<ApiResponse<ShopNoticeResponse>> getNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid);
}
