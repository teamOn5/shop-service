package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCategoryUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import com.teamon5.livepick.shop.service.ShopCategoryService;
import com.teamon5.livepick.shop.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 오너만 사용할 수 있는 쇼핑몰 관리 API (쇼핑몰 정보·운영 상태·고객센터·카테고리 수정, 사업자 정보)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/owner/shop/{shopUuid}")
public class OwnerShopController {

    private final ShopService shopService;
    private final ShopBusinessInfoService shopBusinessInfoService;
    private final ShopCategoryService shopCategoryService;

    // SHOP-03 쇼핑몰 정보 수정
    @PatchMapping
    public ResponseEntity<ShopResponse> updateShop(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopUpdateRequest request
    ) {
        return ResponseEntity.ok(shopService.updateShop(shopUuid, request));
    }

    // SHOP-04 쇼핑몰 운영 상태 변경
    @PatchMapping("/operating-status")
    public ResponseEntity<ShopResponse> changeOperatingStatus(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopOperatingStatusRequest request
    ) {
        return ResponseEntity.ok(shopService.changeOperatingStatus(shopUuid, request));
    }

    // SHOP-05 사업자 정보 조회
    @GetMapping("/business-info")
    public ResponseEntity<ShopBusinessInfoResponse> getBusinessInfo(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopBusinessInfoService.getBusinessInfo(shopUuid));
    }

    // SHOP-06 사업자 정보 수정
    @PatchMapping("/business-info")
    public ResponseEntity<ShopBusinessInfoResponse> updateBusinessInfo(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopBusinessInfoUpdateRequest request
    ) {
        return ResponseEntity.ok(shopBusinessInfoService.updateBusinessInfo(shopUuid, request));
    }

    // SHOP-07 사업자 정보 인증 요청
    @PostMapping("/business-info/verification-requests")
    public ResponseEntity<ShopBusinessInfoResponse> requestVerification(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopBusinessInfoService.requestVerification(shopUuid));
    }

    // SHOP-09 쇼핑몰 카테고리 수정 (최대 3개, 전달한 목록으로 교체)
    @PutMapping("/categories")
    public ResponseEntity<ShopCategoryResponse> updateCategories(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopCategoryUpdateRequest request
    ) {
        return ResponseEntity.ok(shopCategoryService.updateCategories(shopUuid, request));
    }

    // SHOP-11 고객센터 정보 수정
    @PatchMapping("/customer-service")
    public ResponseEntity<ShopCustomerServiceResponse> updateCustomerService(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopCustomerServiceUpdateRequest request
    ) {
        return ResponseEntity.ok(shopService.updateCustomerService(shopUuid, request));
    }
}
