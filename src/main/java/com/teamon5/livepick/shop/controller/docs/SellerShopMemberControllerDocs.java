package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.response.InvitationCodeResponse;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopMemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_403_OWNER_ONLY;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.OWNER_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;

@Tag(name = "Seller - Members", description = "직원 초대코드와 구성원 관리 (모두 OWNER 전용)")
public interface SellerShopMemberControllerDocs {

    @Operation(summary = "SHOP-17 구성원 목록", description = "OWNER와 활성 STAFF 목록입니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "OWNER가 아님 (SHOP4031) / 관리자가 아님 (SHOP4030)",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_OWNER_ONLY)))
    })
    ResponseEntity<ApiResponse<SellerResponse<List<ShopMemberResponse>>>> getMembers(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-18 초대코드 조회", description = "초대코드가 없으면 새로 발급합니다 (만료 없음)." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "OWNER가 아님 (SHOP4031)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "코드 발급 실패 (SHOP5000)")
    })
    ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> getInvitationCode(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-19 초대코드 재설정", description = "기존 코드를 무효로 하고 새 코드를 발급합니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "재설정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "OWNER가 아님 (SHOP4031)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "정지된 쇼핑몰 (SHOP40915)")
    })
    ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> resetInvitationCode(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "SHOP-21 직원 삭제",
            description = "직원을 구성원에서 뺍니다 (행은 남기고 삭제 일시 기록). 삭제된 직원은 즉시 모든 셀러 API와 내부 권한 조회에서 403이 됩니다. "
                    + "성공 시 본문 없이 204." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "삭제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "OWNER가 아님 (SHOP4031)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "직원 없음 (SHOP4042)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "오너는 삭제 불가 (SHOP4093)")
    })
    ResponseEntity<Void> removeMember(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = "삭제할 직원의 계정 ID (구성원 목록의 계정 UUID)") String memberUserUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
