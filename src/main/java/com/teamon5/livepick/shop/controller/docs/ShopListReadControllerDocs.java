package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.response.ShopListReadResponse;
import com.teamon5.livepick.shop.model.ShopStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PAGE_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PUBLIC_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SIZE_DESC;

@Tag(name = "User - Shop List (Read DB)", description = "쇼핑몰 목록·상세 (MongoDB Read DB shop_list_read 조회, 공개 API). "
        + "이벤트로 반영되므로 원본 변경 후 잠시 늦게 보일 수 있음")
public interface ShopListReadControllerDocs {

    @Operation(summary = "쇼핑몰 목록",
            description = "최근 정보 변경순(같으면 쇼핑몰 ID 역순)입니다. shopStatus를 안 보내면 영업·휴업 쇼핑몰 모두, "
                    + "승인 대기·정지로 걸러도 빈 목록입니다. "
                    + "productCount·categoryList·likeCount는 아직 공급하는 서비스가 없어 항상 0·빈 목록입니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 값·상태 값 오류 (COMMON4000)")
    })
    ResponseEntity<ApiResponse<PagedModel<ShopListReadResponse>>> getShopListReads(
            @Parameter(description = "운영 상태 필터 (ACTIVE / INACTIVE, 생략 가능)") ShopStatus shopStatus,
            @Parameter(description = PAGE_DESC) int page,
            @Parameter(description = SIZE_DESC) int size);

    @Operation(summary = "쇼핑몰 상세 (Read DB)", description = "Read DB의 쇼핑몰 한 건입니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 공개되지 않은 쇼핑몰 (SHOP4040)")
    })
    ResponseEntity<ApiResponse<ShopListReadResponse>> getShopListRead(@Parameter(description = SHOP_UUID_DESC) String shopUuid);
}
