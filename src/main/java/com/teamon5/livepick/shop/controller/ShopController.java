package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 수정: 컨벤션에 맞춰 경로를 /api/v1/shops로 변경하고 쇼핑몰 정보 API 구현
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shops/{shopUuid}")
public class ShopController {

    private final ShopService shopService;

    // SHOP-02 쇼핑몰 정보 조회
    @GetMapping
    public ResponseEntity<ShopResponse> getShop(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getShop(shopUuid));
    }

    // SHOP-03 쇼핑몰 정보 수정 (오너)
    @PatchMapping
    public ResponseEntity<ShopResponse> updateShop(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopUpdateRequest request
    ) {
        return ResponseEntity.ok(shopService.updateShop(shopUuid, request));
    }

    // SHOP-04 쇼핑몰 영업 상태 변경 (오너)
    @PatchMapping("/operating-status")
    public ResponseEntity<ShopResponse> changeOperatingStatus(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopOperatingStatusRequest request
    ) {
        return ResponseEntity.ok(shopService.changeOperatingStatus(shopUuid, request));
    }

    // SHOP-10 고객센터 정보 조회
    @GetMapping("/customer-service")
    public ResponseEntity<ShopCustomerServiceResponse> getCustomerService(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getCustomerService(shopUuid));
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
