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

@Tag(name = "판매자 직원 관리", description = "초대코드로 직원을 모으고 관리하는 쇼핑몰 주인 전용 API")
public interface SellerShopMemberControllerDocs {

    @Operation(summary = "직원 목록 조회", description = "쇼핑몰 주인과 현재 직원 목록을 조회합니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 주인이 아님",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_OWNER_ONLY)))
    })
    ResponseEntity<ApiResponse<SellerResponse<List<ShopMemberResponse>>>> getMembers(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "초대코드 조회", description = "직원 초대코드를 조회합니다. 코드가 없으면 새로 만들어 주고, 코드는 만료되지 않습니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 주인이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "코드 발급 실패")
    })
    ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> getInvitationCode(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "초대코드 새로 만들기", description = "기존 초대코드를 못 쓰게 하고 새 코드를 만듭니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "재설정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 주인이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "정지된 쇼핑몰")
    })
    ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> resetInvitationCode(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);

    @Operation(summary = "직원 삭제",
            description = "직원을 쇼핑몰에서 내보냅니다. 내보낸 직원은 바로 이 쇼핑몰의 판매자 기능을 쓸 수 없습니다. "
                    + "성공하면 응답 본문 없이 204를 돌려줍니다." + OWNER_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "삭제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "쇼핑몰 주인이 아님"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "직원 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "쇼핑몰 주인은 내보낼 수 없음")
    })
    ResponseEntity<Void> removeMember(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = "내보낼 직원의 계정 UUID (직원 목록에서 확인)") String memberUserUuid,
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid);
}
