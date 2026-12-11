package com.teamon5.livepick.shop.controller.docs;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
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

@Tag(name = "쇼핑몰 둘러보기", description = "회원이 쇼핑몰 목록을 둘러보는 공개 API. "
        + "쇼핑몰 정보가 바뀌면 몇 초 뒤에 반영될 수 있음")
public interface ShopListReadControllerDocs {

    @Operation(summary = "쇼핑몰 목록 조회",
            description = "쇼핑몰 목록을 최근에 정보가 바뀐 순서로 보여 줍니다. 상태(shopStatus)를 안 보내면 영업·휴업 쇼핑몰을 모두 보여 줍니다. "
                    // [수정 2026-12-10] 좋아요 수(likeCount) 응답 필드 제거에 맞춰 문구에서 제외
                    + "검색어(keyword)를 보내면 이름이나 설명에 그 글자가 들어간 쇼핑몰만 보여 줍니다(영문 대소문자 구분 없음). "
                    + "상품 수·카테고리는 아직 채워 주는 서비스가 없어 0 또는 빈 목록으로 나옵니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 페이지 값 또는 상태 값")
    })
    ResponseEntity<ApiResponse<PagedModel<ShopListReadResponse>>> getShopListReads(
            @Parameter(description = "상태로 거르기 (영업 ACTIVE, 휴업 INACTIVE, 안 보내도 됨)") ShopStatus shopStatus,
            @Parameter(description = "이름·설명 검색어, 최대 100자 (안 보내도 됨)")
            @Size(max = 100, message = "검색어는 100자 이하여야 합니다.") String keyword,
            // [수정 2026-12-10] 페이지 검증은 여기 한 곳에만 선언 (구현 Controller에 다시 쓰면 HV000151)
            @Parameter(description = PAGE_DESC) @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @Parameter(description = SIZE_DESC)
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size);

    @Operation(summary = "쇼핑몰 카드 상세 조회", description = "쇼핑몰 목록에 보이는 쇼핑몰 한 개의 정보를 조회합니다." + PUBLIC_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "없거나 볼 수 없는 쇼핑몰")
    })
    ResponseEntity<ApiResponse<ShopListReadResponse>> getShopListRead(@Parameter(description = SHOP_UUID_DESC) String shopUuid);
}
