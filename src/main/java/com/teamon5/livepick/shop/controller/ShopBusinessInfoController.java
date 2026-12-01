package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shops/{shopUuid}/business-info")
public class ShopBusinessInfoController {

    private final ShopBusinessInfoService shopBusinessInfoService;

    // SHOP-05 사업자 정보 조회
    @GetMapping
    public ResponseEntity<ShopBusinessInfoResponse> getBusinessInfo(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopBusinessInfoService.getBusinessInfo(shopUuid));
    }

    // SHOP-06 사업자 정보 수정 (오너)
    @PatchMapping
    public ResponseEntity<ShopBusinessInfoResponse> updateBusinessInfo(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopBusinessInfoUpdateRequest request
    ) {
        return ResponseEntity.ok(shopBusinessInfoService.updateBusinessInfo(shopUuid, request));
    }

    // SHOP-07 사업자 정보 인증 요청 (오너)
    @PostMapping("/verification-requests")
    public ResponseEntity<ShopBusinessInfoResponse> requestVerification(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopBusinessInfoService.requestVerification(shopUuid));
    }
}
