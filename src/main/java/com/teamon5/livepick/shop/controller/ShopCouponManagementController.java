package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopCouponCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCouponUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import com.teamon5.livepick.shop.service.ShopCouponService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 오너와 직원이 함께 사용하는 쿠폰 관리 API
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/owner/shop/{shopUuid}/coupons", "/api/v1/staff/shop/{shopUuid}/coupons"})
public class ShopCouponManagementController {

    private final ShopCouponService shopCouponService;

    // SHOP-24 쿠폰 목록 조회 (비활성화된 쿠폰 포함, 페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<PagedModel<ShopCouponResponse>> getCoupons(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopCouponService.getCoupons(shopUuid, page, size)));
    }

    // SHOP-25 쿠폰 등록 (일반 쿠폰, 라이브 쿠폰)
    @PostMapping
    public ResponseEntity<ShopCouponResponse> createCoupon(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopCouponCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shopCouponService.createCoupon(shopUuid, request));
    }

    // SHOP-29 고객에게 공개 가능한 쿠폰 조회
    @GetMapping("/available")
    public ResponseEntity<List<ShopCouponResponse>> getAvailableCoupons(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCouponService.getAvailableCoupons(shopUuid));
    }

    // SHOP-26 쿠폰 상세 조회 (비활성화된 쿠폰 포함)
    @GetMapping("/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> getCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid
    ) {
        return ResponseEntity.ok(shopCouponService.getCoupon(shopUuid, couponUuid));
    }

    // SHOP-27 쿠폰 수정
    @PatchMapping("/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> updateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid,
            @Valid @RequestBody ShopCouponUpdateRequest request
    ) {
        return ResponseEntity.ok(shopCouponService.updateCoupon(shopUuid, couponUuid, request));
    }

    // SHOP-28 쿠폰 삭제 (이미 발급된 쿠폰 보호를 위해 비활성화로 처리)
    @DeleteMapping("/{couponUuid}")
    public ResponseEntity<Void> deactivateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid
    ) {
        shopCouponService.deactivateCoupon(shopUuid, couponUuid);

        return ResponseEntity.noContent().build();
    }
}
