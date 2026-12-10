package com.teamon5.livepick.shop.controller.docs;

import com.teamon5.livepick.shop.dto.request.InternalShopStatusRequest;
import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import com.teamon5.livepick.shop.dto.response.ShopPermissionResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_403_NOT_ADMIN;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ERROR_404_SHOP;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.INTERNAL_AUTH;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.PAGE_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SHOP_UUID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.SIZE_DESC;

@Tag(name = "내부 쇼핑몰 API", description = "다른 서비스가 서버끼리 호출하는 API (프론트 사용 안 함)")
public interface InternalShopControllerDocs {

    @Operation(summary = "쇼핑몰 이름·상태 조회",
            description = "쇼핑몰 이름과 상태(승인 대기 PENDING, 영업 ACTIVE, 휴업 INACTIVE, 정지 SUSPENDED)를 조회합니다. "
                    + "\n\n**사용하는 서비스**: 주문 서비스 (주문할 수 있는 쇼핑몰인지 확인)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(examples = @ExampleObject(value = """
                    {"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01","shopName":"모노아카이브","shopStatus":"ACTIVE"}"""))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<InternalShopResponse> getShop(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "쇼핑몰 주인·직원 목록 조회",
            description = "현재 활동 중인 쇼핑몰 주인과 직원을 들어온 순서대로 돌려줍니다. "
                    + "`accountId`는 각 사람의 계정 UUID입니다."
                    + "\n\n**사용하는 서비스**: 아직 없음 (알림 받을 사람 찾기 등에 사용 예정)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공", content = @Content(examples = @ExampleObject(value = """
                    [{"shopAdminId":1,"shopId":10,"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01",\
                    "accountId":"0b3f6c1e-2222-4b7d-8f00-1a2b3c4d5e6f","adminRole":"OWNER"},\
                    {"shopAdminId":2,"shopId":10,"shopUuid":"6f1c2a9e-1111-4c1a-9a51-0b6a3f1d2e01",\
                    "accountId":"9d8c7b6a-3333-4e5f-9a00-abcdefabcdef","adminRole":"STAFF"}]"""))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<List<ShopOperatorResponse>> getOperators(@Parameter(description = SHOP_UUID_DESC) String shopUuid);

    @Operation(summary = "회원의 쇼핑몰 권한 확인",
            description = "회원이 이 쇼핑몰의 주인(OWNER)인지 직원(STAFF)인지 알려 줍니다. "
                    + "삭제·정지된 직원이나 다른 쇼핑몰 회원이면 권한 없음(403)으로 응답합니다."
                    + "\n\n**사용하는 서비스**: 라이브·주문·쿠폰 서비스 (판매자 기능을 쓸 수 있는지 확인)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "관리자임", content = @Content(examples = {
                    @ExampleObject(name = "OWNER", value = "{\"shopRole\":\"OWNER\"}"),
                    @ExampleObject(name = "STAFF", value = "{\"shopRole\":\"STAFF\"}")
            })),
            @ApiResponse(responseCode = "403", description = "관리자가 아님",
                    content = @Content(examples = @ExampleObject(value = ERROR_403_NOT_ADMIN))),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<ShopPermissionResponse> getPermission(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @Parameter(description = "확인할 계정 ID (요청한 사용자의 X-Account-Id 값)") String accountId);

    // [추가 2026-12-10] 쇼핑몰 구독자 목록 (서비스 간 호출)
    @Operation(summary = "쇼핑몰 구독자 목록 조회",
            description = "쇼핑몰을 구독 중인 회원을 최근 구독순으로 돌려줍니다. 구독을 해지한 회원은 빠집니다. "
                    + "`subscriberUuid`는 구독한 회원의 계정 UUID, `subscribedAt`은 구독(재구독) 일시입니다. "
                    + "회원 이름·프로필은 없으므로 필요하면 회원 서비스에서 UUID로 조회합니다. "
                    + "판매자 로그인 정보나 계정 헤더(X-Account-Id) 없이 호출합니다."
                    + "\n\n**사용하는 서비스**: 다른 백엔드 서비스 (구독자 대상 처리)" + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공 (구독자가 없으면 content가 빈 배열)",
                    content = @Content(examples = @ExampleObject(value = """
                    {"content":[{"subscriberUuid":"0b3f6c1e-2222-4b7d-8f00-1a2b3c4d5e6f","subscribedAt":"2026-12-10T14:30:00"},\
                    {"subscriberUuid":"9d8c7b6a-3333-4e5f-9a00-abcdefabcdef","subscribedAt":"2026-12-09T10:00:00"}],\
                    "page":{"size":20,"number":0,"totalElements":2,"totalPages":1}}"""))),
            @ApiResponse(responseCode = "400", description = "페이지 값 오류 (page 0 미만, size 1~100 밖)"),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음",
                    content = @Content(examples = @ExampleObject(value = ERROR_404_SHOP)))
    })
    ResponseEntity<PagedModel<ShopSubscriberResponse>> getSubscribers(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            // 페이지 검증은 Service의 PageRequestValidator가 함 (400 SHOP40013·SHOP40014)
            // 이 인터페이스에 @Min/@Max를 두면 기존 changeStatus의 @Valid 선언과 충돌(HV000151)해 내부 API 전체가 500이 됨
            @Parameter(description = PAGE_DESC) int page,
            @Parameter(description = SIZE_DESC) int size);

    @Operation(summary = "쇼핑몰 승인·정지 (관리자)",
            description = "쇼핑몰을 승인(ACTIVE)하거나 정지(SUSPENDED)합니다. "
                    + "승인은 승인 대기나 정지 상태에서만 할 수 있고, 이미 같은 상태면 바꾸지 않고 현재 정보를 돌려줍니다."
                    + "\n\n**사용하는 서비스**: 관리자 기능 (아직 없음)"
                    + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "변경 성공"),
            @ApiResponse(responseCode = "400", description = "ACTIVE·SUSPENDED가 아닌 값"),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음"),
            @ApiResponse(responseCode = "409", description = "승인할 수 없는 상태, 삭제된 쇼핑몰")
    })
    ResponseEntity<InternalShopResponse> changeStatus(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "바꿀 상태", content = @Content(
                    examples = @ExampleObject(value = "{\"shopStatus\":\"ACTIVE\"}")))
            InternalShopStatusRequest request);

    @Operation(summary = "사업자 인증 승인·반려 (관리자)",
            description = "인증을 요청한 사업자 정보를 승인(VERIFIED)하거나 반려(REJECTED)합니다. "
                    + "반려할 때는 사유(최대 500자)를 꼭 적어야 합니다. 이미 같은 결과면 바꾸지 않고 현재 정보를 돌려줍니다."
                    + "\n\n**사용하는 서비스**: 관리자 기능 (아직 없음)"
                    + INTERNAL_AUTH)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "반영 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 결과 값, 반려 사유 누락"),
            @ApiResponse(responseCode = "404", description = "쇼핑몰 없음, 사업자 정보 없음"),
            @ApiResponse(responseCode = "409", description = "인증 요청 상태가 아님")
    })
    ResponseEntity<ShopBusinessInfoResponse> applyVerificationResult(
            @Parameter(description = SHOP_UUID_DESC) String shopUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "인증 결과", content = @Content(examples = {
                    @ExampleObject(name = "승인", value = "{\"verificationStatus\":\"VERIFIED\"}"),
                    @ExampleObject(name = "반려", value = "{\"verificationStatus\":\"REJECTED\",\"rejectionReason\":\"사업자등록증 이미지가 흐립니다.\"}")
            }))
            InternalVerificationResultRequest request);
}
