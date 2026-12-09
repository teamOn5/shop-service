package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.SellerShopsControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.request.InvitationAcceptRequest;
import com.teamon5.livepick.shop.dto.request.ShopCreateRequest;
import com.teamon5.livepick.shop.dto.response.InvitationAcceptResponse;
import com.teamon5.livepick.shop.dto.response.MyShopListResponse;
import com.teamon5.livepick.shop.dto.response.ShopCreateResponse;
import com.teamon5.livepick.shop.dto.response.ShopUrlAvailabilityResponse;
import com.teamon5.livepick.shop.service.ShopCreationService;
import com.teamon5.livepick.shop.service.ShopInvitationService;
import com.teamon5.livepick.shop.service.ShopMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 특정 쇼핑몰에 속하지 않는 판매자 API (내 쇼핑몰 목록, 쇼핑몰 개설 신청, 초대코드 참여)
// 아직 쇼핑몰이 없는 사용자도 호출하므로 SellerResponse(sellerRole)로 감싸지 않음
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shops")
public class SellerShopsController implements SellerShopsControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌 (DB의 user_uuid 계열 컬럼 값과 같은 값)
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopMemberService shopMemberService;
    private final ShopInvitationService shopInvitationService;
    private final ShopCreationService shopCreationService;

    // 내 쇼핑몰 목록 (오너로 운영 중 / 직원으로 참여 중)
    @GetMapping
    public ResponseEntity<ApiResponse<MyShopListResponse>> getMyShops(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        return ApiResponses.ok(shopMemberService.getMyShops(userUuid));
    }

    // 쇼핑몰 개설 신청 (만든 사람이 오너, 승인 대기 상태로 생성)
    @PostMapping
    public ResponseEntity<ApiResponse<ShopCreateResponse>> createShop(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @Valid @RequestBody ShopCreateRequest request
    ) {
        return ApiResponses.created(shopCreationService.createShop(userUuid, request));
    }

    // 쇼핑몰 URL 중복 확인
    @GetMapping("/url-availability")
    public ResponseEntity<ApiResponse<ShopUrlAvailabilityResponse>> checkShopUrl(
            @RequestParam("shop_url") String shopUrl
    ) {
        return ApiResponses.ok(shopCreationService.checkShopUrl(shopUrl));
    }

    // SHOP-20 초대코드로 직원 참여
    @PostMapping("/invitations/accept")
    public ResponseEntity<ApiResponse<InvitationAcceptResponse>> acceptInvitation(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @Valid @RequestBody InvitationAcceptRequest request
    ) {
        return ApiResponses.ok(shopInvitationService.acceptInvitation(request.invitationCode(), userUuid));
    }
}
