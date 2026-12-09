package com.teamon5.livepick.shop.controller.docs;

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

@Tag(name = "User - Shop", description = "사용자 화면용 쇼핑몰 조회 (공개 API, MySQL 원본 조회)")
public interface UserShopControllerDocs {

    @Operation(summary = "SHOP-02 쇼핑몰 정보 (사용자)", description = "고객센터 정보를 포함한 쇼핑몰 정보입니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 공개되지 않은 쇼핑몰 (SHOP4040)",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ApiResponse<ShopResponse>> getShop(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "사업자 정보 (사용자)",
            description = "인증 완료(VERIFIED)된 사업자 정보만 공개합니다. 미등록·인증 대기·반려면 data가 null입니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공 (data null 가능)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 공개되지 않은 쇼핑몰 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<ShopPublicBusinessInfoResponse>> getBusinessInfo(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "SHOP-12 공지 목록 (사용자)", description = "고정 공지 먼저, 최근 등록순입니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 값 오류 (COMMON4000)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 공개되지 않은 쇼핑몰 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<PagedModel<ShopNoticeResponse>>> getNotices(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = PAGE_DESC) int page,
            @Parameter(description = SIZE_DESC) int size);

    @Operation(summary = "SHOP-14 공지 상세 (사용자)", description = "공지 한 건을 조회합니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "쇼핑몰·공지 없음 (SHOP4040, SHOP4041)")
    })
    ResponseEntity<ApiResponse<ShopNoticeResponse>> getNotice(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = NOTICE_UUID_DESC) String noticeUuid);
}
