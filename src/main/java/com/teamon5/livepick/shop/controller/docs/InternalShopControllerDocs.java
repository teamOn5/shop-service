package com.teamon5.livepick.shop.controller.docs;

import com.teamon5.livepick.shop.dto.request.InternalShopStatusRequest;
import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import com.teamon5.livepick.shop.dto.response.ShopPermissionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_403_NOT_ADMIN;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_404_SHOP;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.INTERNAL_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;

@Tag(name = "Internal - Shop", description = "다른 서비스가 호출하는 쇼핑몰 내부 API (Gateway 미노출, /api/v1/internal/**)")
public interface InternalShopControllerDocs {

    @Operation(summary = "쇼핑몰 기본 정보·운영 상태 조회",
            description = "쇼핑몰 UUID로 이름과 운영 상태(PENDING/ACTIVE/INACTIVE/SUSPENDED)를 조회합니다. "
                    + "\n\n**호출 서비스**: order (주문 가능 여부 확인)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(examples = @ExampleObject(value = """
                    {"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01","shopName":"모노아카이브","shopStatus":"ACTIVE"}"""))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<InternalShopResponse> getShop(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "쇼핑몰 관리자(OWNER·STAFF) 목록 조회",
            description = "활성 상태이고 삭제되지 않은 관리자만 가입 순서대로 반환합니다. "
                    + "`accountId`는 관리자 계정 ID(= Gateway X-Account-Id 값)입니다."
                    + "\n\n**호출 서비스**: 아직 없음 (알림 대상 조회 등에 사용)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(examples = @ExampleObject(value = """
                    [{"shopAdminId":1,"shopId":10,"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01",\
                    "accountId":"0b3f6c1e-2222-4b7d-8f00-1a2b3c4d5e6f","adminRole":"OWNER"},\
                    {"shopAdminId":2,"shopId":10,"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01",\
                    "accountId":"9d8c7b6a-3333-4e5f-9a00-abcdefabcdef","adminRole":"STAFF"}]"""))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<List<ShopOperatorResponse>> getOperators(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "특정 계정의 쇼핑몰 권한 조회",
            description = "계정이 해당 쇼핑몰의 관리자인지와 역할(OWNER / STAFF)을 반환합니다. "
                    + "STAFF를 다른 값으로 바꾸지 않고 그대로 반환합니다. 삭제·정지된 직원과 다른 쇼핑몰 계정은 403입니다."
                    + "\n\n**호출 서비스**: live, order, coupon (셀러 API 권한 확인)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "관리자임", content = @Content(examples = {
                    @ExampleObject(name = "OWNER", value = "{\"shopRole\":\"OWNER\"}"),
                    @ExampleObject(name = "STAFF", value = "{\"shopRole\":\"STAFF\"}")
            })),
            @ApiResponse(responseCode = "403", description = "관리자가 아님 (SHOP4030)",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_NOT_ADMIN))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ShopPermissionResponse> getPermission(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = "확인할 계정 ID (요청한 사용자의 X-Account-Id 값)") String accountId);

    @Operation(summary = "[관리자] 쇼핑몰 승인·정지",
            description = "심사 승인(ACTIVE) 또는 운영 정지(SUSPENDED)로 바꿉니다. "
                    + "ACTIVE는 승인 대기(PENDING)·정지(SUSPENDED)에서만 가능하고, 같은 상태로 다시 요청하면 변경 없이 현재 값을 반환합니다. "
                    + "상태가 바뀌면 ShopStatusChanged 이벤트를 발행합니다."
                    + "\n\n**호출 서비스**: 관리자 기능 (아직 호출 서비스 없음). ⚠ 현재 호출자 인증이 없어 Gateway에 노출하면 안 됩니다."
                    + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "변경 성공 (InternalShopResponse)"),
            @ApiResponse(responseCode = "400", description = "ACTIVE·SUSPENDED 외의 값 (SHOP40015) 또는 형식 오류 (COMMON4000)"),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040)"),
            @ApiResponse(responseCode = "409", description = "승인할 수 없는 상태 (SHOP40917), 삭제된 쇼핑몰 (SHOP4090)")
    })
    ResponseEntity<InternalShopResponse> changeStatus(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "바꿀 상태", content = @Content(
                    examples = @ExampleObject(value = "{\"shopStatus\":\"ACTIVE\"}")))
            InternalShopStatusRequest request);

    @Operation(summary = "[관리자] 사업자 인증 결과 반영",
            description = "인증 요청(PENDING) 상태의 사업자 정보를 승인(VERIFIED) 또는 반려(REJECTED)합니다. "
                    + "반려 시 사유(최대 500자)가 필수입니다. 같은 결과로 다시 요청하면 변경 없이 현재 값을 반환합니다."
                    + "\n\n**호출 서비스**: 관리자 기능 (아직 호출 서비스 없음). ⚠ 현재 호출자 인증이 없어 Gateway에 노출하면 안 됩니다."
                    + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "반영 성공 (ShopBusinessInfoResponse)"),
            @ApiResponse(responseCode = "400", description = "잘못된 결과 값 (SHOP40016), 반려 사유 누락 (SHOP40017)"),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음 (SHOP4040), 사업자 정보 없음 (SHOP4045)"),
            @ApiResponse(responseCode = "409", description = "인증 요청 상태가 아님 (SHOP40918)")
    })
    ResponseEntity<ShopBusinessInfoResponse> applyVerificationResult(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "인증 결과", content = @Content(examples = {
                    @ExampleObject(name = "승인", value = "{\"verificationStatus\":\"VERIFIED\"}"),
                    @ExampleObject(name = "반려", value = "{\"verificationStatus\":\"REJECTED\",\"rejectionReason\":\"사업자등록증 이미지가 흐립니다.\"}")
            }))
            InternalVerificationResultRequest request);
}
