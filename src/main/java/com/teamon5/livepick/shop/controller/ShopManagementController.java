package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopDashboardResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.service.ShopCategoryService;
import com.teamon5.livepick.shop.service.ShopDashboardService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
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

// 오너와 직원이 함께 사용하는 쇼핑몰 관리 조회 API (같은 기능을 오너·직원 경로로 모두 제공)
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/owner/shop/{shopUuid}", "/api/v1/staff/shop/{shopUuid}"})
public class ShopManagementController {

    private final ShopService shopService;
    private final ShopDashboardService shopDashboardService;
    private final ShopCategoryService shopCategoryService;
    private final ShopSubscriptionService shopSubscriptionService;

    // SHOP-01 대시보드 조회
    @GetMapping("/dashboard")
    public ResponseEntity<ShopDashboardResponse> getDashboard(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopDashboardService.getDashboard(shopUuid));
    }

    // SHOP-02 쇼핑몰 정보 조회
    @GetMapping
    public ResponseEntity<ShopResponse> getShop(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getShop(shopUuid));
    }

    // SHOP-08 쇼핑몰 카테고리 조회
    @GetMapping("/categories")
    public ResponseEntity<ShopCategoryResponse> getCategories(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCategoryService.getCategories(shopUuid));
    }

    // SHOP-10 고객센터 정보 조회
    @GetMapping("/customer-service")
    public ResponseEntity<ShopCustomerServiceResponse> getCustomerService(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getCustomerService(shopUuid));
    }

    // SHOP-23 쇼핑몰 구독자 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping("/subscriptions")
    public ResponseEntity<PagedModel<ShopSubscriberResponse>> getSubscribers(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopSubscriptionService.getSubscribers(shopUuid, page, size)));
    }
}
