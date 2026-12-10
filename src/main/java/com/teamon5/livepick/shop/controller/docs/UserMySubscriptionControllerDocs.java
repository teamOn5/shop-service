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

@Tag(name = "User - Subscription", description = "사용자 쇼핑몰 구독 (로그인 필요)")
public interface UserMySubscriptionControllerDocs {

    @Operation(summary = "USER-SHOP-04 내 구독 쇼핑몰 목록",
            description = "로그인 계정이 구독 중인 쇼핑몰 목록입니다 (최근 구독순, 최대 100개라 페이지 없음). "
                    + "영업(ACTIVE)·휴업(INACTIVE) 쇼핑몰만 포함합니다. "
                    + "shop-service가 가진 정보(이름·소개·로고·상태·구독자 수·구독 일시)만 담고, "
                    + "카테고리·다음 라이브·최근 상품은 각 서비스에서 조회합니다. logoUrl은 만료되는 임시 URL입니다."
                    + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공 (구독이 없으면 빈 배열)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "X-Account-Id 누락·형식 오류 (COMMON4010)")
    })
    ResponseEntity<ApiResponse<List<MySubscribedShopResponse>>> getMySubscribedShops(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
