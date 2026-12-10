package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.response.MySubscribedShopResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.LOGIN_AUTH;

@Tag(name = "쇼핑몰 구독", description = "회원이 쇼핑몰을 구독·구독 취소하고 내 구독 목록을 보는 API")
public interface UserMySubscriptionControllerDocs {

    @Operation(summary = "내 구독 쇼핑몰 목록 조회",
            description = "내가 구독 중인 쇼핑몰을 최근 구독순으로 보여 줍니다. 구독은 최대 100개라 페이지 없이 한 번에 줍니다. "
                    + "영업·휴업 중인 쇼핑몰만 보입니다. "
                    + "쇼핑몰 이름·소개·로고·상태·구독자 수·구독 날짜만 담고, 카테고리·다음 라이브·최근 상품은 각 서비스에서 따로 조회합니다. "
                    + "로고 주소는 잠시 뒤 만료됩니다."
                    + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공 (구독이 없으면 빈 목록)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "로그인하지 않음")
    })
    ResponseEntity<ApiResponse<List<MySubscribedShopResponse>>> getMySubscribedShops(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
