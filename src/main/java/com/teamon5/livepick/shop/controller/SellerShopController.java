package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCategoryUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopDashboardResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.service.ShopAdminService;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import com.teamon5.livepick.shop.service.ShopCategoryService;
import com.teamon5.livepick.shop.service.ShopDashboardService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 수정: 오너·직원 경로를 seller 하나로 통합
// 판매자(오너, 직원)가 사용하는 쇼핑몰 관리 API (대시보드, 쇼핑몰 정보·운영 상태, 사업자 정보, 카테고리, 고객센터, 구독자)
// 수정: 모든 응답에 요청자의 sellerRole(OWNER, STAFF)을 함께 담음
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shop/{shopUuid}")
public class SellerShopController {

    // 로그인한 사용자 UUID를 전달받는 헤더 (로그인 담당자와 헤더 이름 확정 시 변경)
    private static final String USER_UUID_HEADER = "X-User-UUID";

    private final ShopAdminService shopAdminService;
    private final ShopService shopService;
    private final ShopDashboardService shopDashboardService;
    private final ShopBusinessInfoService shopBusinessInfoService;
    private final ShopCategoryService shopCategoryService;
    private final ShopSubscriptionService shopSubscriptionService;

    // SHOP-01 대시보드 조회
    @GetMapping("/dashboard")
    public ResponseEntity<SellerResponse<ShopDashboardResponse>> getDashboard(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopDashboardService.getDashboard(shopUuid)));
    }

    // SHOP-02 쇼핑몰 정보 조회
    @GetMapping
    public ResponseEntity<SellerResponse<ShopResponse>> getShop(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopService.getShop(shopUuid)));
    }

    // SHOP-03 쇼핑몰 정보 수정
    @PatchMapping
    public ResponseEntity<SellerResponse<ShopResponse>> updateShop(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopService.updateShop(shopUuid, request)));
    }

    // SHOP-04 쇼핑몰 운영 상태 변경
    @PatchMapping("/operating-status")
    public ResponseEntity<SellerResponse<ShopResponse>> changeOperatingStatus(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopOperatingStatusRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopService.changeOperatingStatus(shopUuid, request)));
    }

    // SHOP-05 사업자 정보 조회
    @GetMapping("/business-info")
    public ResponseEntity<SellerResponse<ShopBusinessInfoResponse>> getBusinessInfo(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopBusinessInfoService.getBusinessInfo(shopUuid)));
    }

    // SHOP-06 사업자 정보 수정
    @PatchMapping("/business-info")
    public ResponseEntity<SellerResponse<ShopBusinessInfoResponse>> updateBusinessInfo(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopBusinessInfoUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole,
                shopBusinessInfoService.updateBusinessInfo(shopUuid, request)));
    }

    // SHOP-07 사업자 정보 인증 요청
    @PostMapping("/business-info/verification-requests")
    public ResponseEntity<SellerResponse<ShopBusinessInfoResponse>> requestVerification(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopBusinessInfoService.requestVerification(shopUuid)));
    }

    // SHOP-08 쇼핑몰 카테고리 조회
    @GetMapping("/categories")
    public ResponseEntity<SellerResponse<ShopCategoryResponse>> getCategories(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopCategoryService.getCategories(shopUuid)));
    }

    // SHOP-09 쇼핑몰 카테고리 수정 (최대 3개, 전달한 목록으로 교체)
    @PutMapping("/categories")
    public ResponseEntity<SellerResponse<ShopCategoryResponse>> updateCategories(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopCategoryUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopCategoryService.updateCategories(shopUuid, request)));
    }

    // SHOP-10 고객센터 정보 조회
    @GetMapping("/customer-service")
    public ResponseEntity<SellerResponse<ShopCustomerServiceResponse>> getCustomerService(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopService.getCustomerService(shopUuid)));
    }

    // SHOP-11 고객센터 정보 수정
    @PatchMapping("/customer-service")
    public ResponseEntity<SellerResponse<ShopCustomerServiceResponse>> updateCustomerService(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopCustomerServiceUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopService.updateCustomerService(shopUuid, request)));
    }

    // SHOP-22 쇼핑몰 구독자 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping("/subscriptions")
    public ResponseEntity<SellerResponse<PagedModel<ShopSubscriberResponse>>> getSubscribers(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole,
                new PagedModel<>(shopSubscriptionService.getSubscribers(shopUuid, page, size))));
    }
}
