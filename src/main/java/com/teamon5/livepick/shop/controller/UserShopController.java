package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.service.ShopCategoryService;
import com.teamon5.livepick.shop.service.ShopCouponService;
import com.teamon5.livepick.shop.service.ShopNoticeService;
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

import java.util.List;

// 일반 사용자가 쇼핑몰 화면에서 조회하는 API (조회만 가능)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/{shopUuid}")
public class UserShopController {

    private final ShopService shopService;
    private final ShopCategoryService shopCategoryService;
    private final ShopNoticeService shopNoticeService;
    private final ShopCouponService shopCouponService;

    // SHOP-02 쇼핑몰 정보 조회 (고객센터 정보 포함)
    @GetMapping
    public ResponseEntity<ShopResponse> getShop(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getShop(shopUuid));
    }

    // SHOP-08 쇼핑몰 카테고리 조회
    @GetMapping("/categories")
    public ResponseEntity<ShopCategoryResponse> getCategories(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCategoryService.getCategories(shopUuid));
    }

    // SHOP-12 공지 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping("/notices")
    public ResponseEntity<PagedModel<ShopNoticeResponse>> getNotices(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopNoticeService.getNotices(shopUuid, page, size)));
    }

    // SHOP-14 공지 상세 조회
    @GetMapping("/notices/{noticeUuid}")
    public ResponseEntity<ShopNoticeResponse> getNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid
    ) {
        return ResponseEntity.ok(shopNoticeService.getNotice(shopUuid, noticeUuid));
    }

    // SHOP-29 다운로드 가능한 쿠폰 목록 조회
    @GetMapping("/coupons/available")
    public ResponseEntity<List<ShopCouponResponse>> getAvailableCoupons(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCouponService.getAvailableCoupons(shopUuid));
    }

    // SHOP-26 쿠폰 상세 조회 (비활성화된 쿠폰은 조회 불가)
    @GetMapping("/coupons/{couponUuid}")
    public ResponseEntity<ShopCouponResponse> getCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid
    ) {
        return ResponseEntity.ok(shopCouponService.getActiveCoupon(shopUuid, couponUuid));
    }
}
