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

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shops/{shopUuid}/coupons")
public class ShopCouponController {

    private final ShopCouponService shopCouponService;

    // SHOP-25 쿠폰 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<PagedModel<ShopCouponResponse>> getCoupons(
            @PathVariable String shopUuid,
            // 수정: 잘못된 page, size 요청은 서비스까지 가지 않고 400(Bad Request)으로 응답
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopCouponService.getCoupons(shopUuid, page, size)));
    }

    // SHOP-26 쿠폰 등록 (일반 쿠폰, 라이브 쿠폰)
    @PostMapping
    public ResponseEntity<ShopCouponResponse> createCoupon(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopCouponCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shopCouponService.createCoupon(shopUuid, request));
    }

    // SHOP-30 다운로드 가능한 쿠폰 목록 조회
    @GetMapping("/available")
    public ResponseEntity<List<ShopCouponResponse>> getAvailableCoupons(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCouponService.getAvailableCoupons(shopUuid));
    }

    // SHOP-27 쿠폰 상세 조회
    @GetMapping("/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> getCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid
    ) {
        return ResponseEntity.ok(shopCouponService.getCoupon(shopUuid, couponUuid));
    }

    // SHOP-28 쿠폰 수정
    @PatchMapping("/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> updateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid,
            @Valid @RequestBody ShopCouponUpdateRequest request
    ) {
        return ResponseEntity.ok(shopCouponService.updateCoupon(shopUuid, couponUuid, request));
    }

    // SHOP-29 쿠폰 삭제 (이미 발급된 쿠폰 보호를 위해 비활성화로 처리)
    @DeleteMapping("/{couponUuid}")
    public ResponseEntity<Void> deactivateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid
    ) {
        shopCouponService.deactivateCoupon(shopUuid, couponUuid);

        return ResponseEntity.noContent().build();
    }
}
