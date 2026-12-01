package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import com.teamon5.livepick.shop.service.ShopCouponService;
import com.teamon5.livepick.shop.service.ShopService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 다른 서비스가 FeignClient로 호출하는 내부 API (Gateway로 외부에 노출하지 않음)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/internal")
public class InternalShopController {

    private final ShopService shopService;
    private final ShopCouponService shopCouponService;

    // 쇼핑몰 식별자와 운영 상태 조회
    @GetMapping("/shops/{shopUuid}")
    public ResponseEntity<InternalShopResponse> getShop(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getShopForInternal(shopUuid));
    }

    // 쿠폰 상세 조회
    @GetMapping("/coupons/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> getCoupon(@PathVariable String couponUuid) {
        return ResponseEntity.ok(shopCouponService.getCouponForInternal(couponUuid));
    }

    // 쇼핑몰에 등록된 쿠폰 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping("/shops/{shopUuid}/coupons")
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
}
