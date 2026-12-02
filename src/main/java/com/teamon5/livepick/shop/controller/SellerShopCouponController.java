package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopCouponCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCouponUpdateRequest;
import com.teamon5.livepick.shop.dto.response.SellerResponse;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.service.ShopAdminService;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 수정: 오너·직원 경로를 seller 하나로 통합
// 판매자(오너, 직원)가 사용하는 쿠폰 관리 API
// 수정: 모든 응답에 요청자의 sellerRole(OWNER, STAFF)을 함께 담음
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shop/{shopUuid}/coupons")
public class SellerShopCouponController {

    // 로그인한 사용자 UUID를 전달받는 헤더 (로그인 담당자와 헤더 이름 확정 시 변경)
    private static final String USER_UUID_HEADER = "X-User-UUID";

    private final ShopAdminService shopAdminService;
    private final ShopCouponService shopCouponService;

    // SHOP-23 쿠폰 목록 조회 (비활성화된 쿠폰 포함, 페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<SellerResponse<PagedModel<ShopCouponResponse>>> getCoupons(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole,
                new PagedModel<>(shopCouponService.getCoupons(shopUuid, page, size))));
    }

    // SHOP-24 쿠폰 등록 (일반 쿠폰, 라이브 쿠폰)
    @PostMapping
    public ResponseEntity<SellerResponse<ShopCouponResponse>> createCoupon(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopCouponCreateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SellerResponse.of(sellerRole, shopCouponService.createCoupon(shopUuid, request)));
    }

    // SHOP-28 고객에게 공개 가능한 쿠폰 조회
    @GetMapping("/available")
    public ResponseEntity<SellerResponse<List<ShopCouponResponse>>> getAvailableCoupons(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopCouponService.getAvailableCoupons(shopUuid)));
    }

    // SHOP-25 쿠폰 상세 조회 (비활성화된 쿠폰 포함)
    @GetMapping("/{couponUuid}")
    public ResponseEntity<SellerResponse<ShopCouponResponse>> getCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, shopCouponService.getCoupon(shopUuid, couponUuid)));
    }

    // SHOP-26 쿠폰 수정
    @PatchMapping("/{couponUuid}")
    public ResponseEntity<SellerResponse<ShopCouponResponse>> updateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid,
            @Valid @RequestBody ShopCouponUpdateRequest request
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole,
                shopCouponService.updateCoupon(shopUuid, couponUuid, request)));
    }

    // SHOP-27 쿠폰 삭제 (이미 발급된 쿠폰 보호를 위해 비활성화로 처리)
    // 수정: 삭제 응답에도 sellerRole을 담기 위해 204 대신 200으로 응답 (data는 null)
    @DeleteMapping("/{couponUuid}")
    public ResponseEntity<SellerResponse<Void>> deactivateCoupon(
            @PathVariable String shopUuid,
            @PathVariable String couponUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        ShopAdminRole sellerRole = shopAdminService.getSellerRole(shopUuid, userUuid);
        shopCouponService.deactivateCoupon(shopUuid, couponUuid);

        return ResponseEntity.ok(SellerResponse.of(sellerRole, null));
    }
}
