package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.SellerShopNoticeControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.request.ShopNoticeCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopNoticeUpdateRequest;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.service.ShopAdminService;
import com.teamon5.livepick.shop.service.ShopNoticeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 수정: 오너·직원 경로를 seller 하나로 통합
// 판매자(오너, 직원)가 사용하는 공지 관리 API
// 수정: 모든 응답에 요청자의 sellerRole(OWNER, STAFF)을 함께 담음
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shop/{shopUuid}/notices")
public class SellerShopNoticeController implements SellerShopNoticeControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌 (DB의 user_uuid 계열 컬럼 값과 같은 값)
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopAdminService shopAdminService;
    private final ShopNoticeService shopNoticeService;

    // SHOP-12 공지 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<ApiResponse<SellerResponse<PagedModel<ShopNoticeResponse>>>> getNotices(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole,
                new PagedModel<>(shopNoticeService.getNotices(shopUuid, page, size))));
    }

    // SHOP-13 공지 등록
    @PostMapping
    public ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> createNotice(
            @PathVariable String shopUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @Valid @RequestBody ShopNoticeCreateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ApiResponses.created(SellerResponse.of(sellerRole, shopNoticeService.createNotice(shopUuid, request)));
    }

    // SHOP-14 공지 상세 조회
    @GetMapping("/{noticeUuid}")
    public ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> getNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole, shopNoticeService.getNotice(shopUuid, noticeUuid)));
    }

    // SHOP-15 공지 수정
    @PatchMapping("/{noticeUuid}")
    public ResponseEntity<ApiResponse<SellerResponse<ShopNoticeResponse>>> updateNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @Valid @RequestBody ShopNoticeUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole,
                shopNoticeService.updateNotice(shopUuid, noticeUuid, request)));
    }

    // SHOP-16 공지 삭제
    // 수정: 삭제 응답에도 sellerRole을 담기 위해 204 대신 200으로 응답 (data는 null)
    @DeleteMapping("/{noticeUuid}")
    public ResponseEntity<ApiResponse<SellerResponse<Void>>> deleteNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid,
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);
        shopNoticeService.deleteNotice(shopUuid, noticeUuid);

        return ApiResponses.ok(SellerResponse.of(sellerRole, null));
    }
}
