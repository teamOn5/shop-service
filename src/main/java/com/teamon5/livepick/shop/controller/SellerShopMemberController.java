package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.SellerShopMemberControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.response.InvitationCodeResponse;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopMemberResponse;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.service.ShopAdminService;
import com.teamon5.livepick.shop.service.ShopInvitationService;
import com.teamon5.livepick.shop.service.ShopMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 쇼핑몰 직원 초대코드와 구성원 관리 API (모두 오너 전용)
// 직원이 API를 직접 호출해도 getOwnerRole에서 막음
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shop/{shopUuid}")
public class SellerShopMemberController implements SellerShopMemberControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌 (DB의 user_uuid 계열 컬럼 값과 같은 값)
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopAdminService shopAdminService;
    private final ShopInvitationService shopInvitationService;
    private final ShopMemberService shopMemberService;

    // SHOP-17 쇼핑몰 구성원 목록 조회
    @GetMapping("/members")
    public ResponseEntity<ApiResponse<SellerResponse<List<ShopMemberResponse>>>> getMembers(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getOwnerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole, shopMemberService.getMembers(shopUuid)));
    }

    // SHOP-18 초대코드 조회 (코드가 없으면 새로 발급)
    @GetMapping("/invitation-code")
    public ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> getInvitationCode(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getOwnerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole, shopInvitationService.getInvitationCode(shopUuid)));
    }

    // SHOP-19 초대코드 재설정
    @PostMapping("/invitation-code/reset")
    public ResponseEntity<ApiResponse<SellerResponse<InvitationCodeResponse>>> resetInvitationCode(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getOwnerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole, shopInvitationService.resetInvitationCode(shopUuid)));
    }

    // SHOP-21 직원 삭제 (성공하면 본문 없이 204)
    @DeleteMapping("/members/{memberUserUuid}")
    public ResponseEntity<Void> removeMember(
            @PathVariable String shopUuid,
            @PathVariable String memberUserUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        shopAdminService.getOwnerRole(shopUuid, userUuid);
        shopMemberService.removeMember(shopUuid, memberUserUuid, userUuid);

        return ResponseEntity.noContent().build();
    }
}
