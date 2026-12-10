package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.InternalShopControllerDocs;
import com.teamon5.livepick.shop.dto.request.InternalShopStatusRequest;
import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import com.teamon5.livepick.shop.dto.response.ShopPermissionResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.service.ShopAdminService;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
import com.teamon5.livepick.shop.service.ShopService;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 다른 서비스가 FeignClient로 호출하는 내부 API (Gateway로 외부에 노출하지 않음)
// 수정: 성공 응답은 ApiResponse로 감싸지 않고 본문만 반환 (live·order-service FeignClient 계약)
// 실패 응답은 기존과 같이 ApiResponse 에러 형식 + HTTP 상태(403·404·409 등)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/internal")
public class InternalShopController implements InternalShopControllerDocs {

    private final ShopService shopService;
    private final ShopAdminService shopAdminService;
    private final ShopBusinessInfoService shopBusinessInfoService;
    // [추가 2026-12-10] 구독자 목록 내부 조회용 (판매자 API와 같은 Service 재사용)
    private final ShopSubscriptionService shopSubscriptionService;

    // 쇼핑몰 식별자와 운영 상태 조회
    @GetMapping("/shops/{shopUuid}")
    public ResponseEntity<InternalShopResponse> getShop(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopService.getShopForInternal(shopUuid));
    }

    // 추가: 쇼핑몰 관리자(오너·직원) 목록 조회
    @GetMapping("/shops/{shopUuid}/operators")
    public ResponseEntity<List<ShopOperatorResponse>> getOperators(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopAdminService.getOperators(shopUuid));
    }

    // 추가: 쇼핑몰 관리자 권한 조회
    // 경로의 accountId: Gateway가 넘겨준 계정 ID(X-Account-Id). URL 형태는 기존과 같아 live·order·coupon 호출 그대로 동작
    // 쇼핑몰이 없으면 404, 해당 쇼핑몰 관리자가 아니면 403
    @GetMapping("/shops/{shopUuid}/admins/{accountId}/permissions")
    public ResponseEntity<ShopPermissionResponse> getPermission(
            @PathVariable String shopUuid,
            @PathVariable String accountId
    ) {
        return ResponseEntity.ok(new ShopPermissionResponse(shopAdminService.getSellerRole(shopUuid, accountId)));
    }

    // [추가 2026-12-10] 쇼핑몰 구독자 목록 조회 (구독 중인 회원만, 최근 구독순, 페이지는 0부터 기본 20개·최대 100개)
    // 판매자 API(/seller/shop/{shopUuid}/subscriptions)와 같은 Service를 쓰되, 서비스 간 호출이라 판매자 권한 확인은 하지 않음
    // 페이지 검증은 Service의 PageRequestValidator가 함 (잘못된 값이면 400 SHOP40013·SHOP40014)
    @GetMapping("/shops/{shopUuid}/subscribers")
    public ResponseEntity<PagedModel<ShopSubscriberResponse>> getSubscribers(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopSubscriptionService.getSubscribers(shopUuid, page, size)));
    }

    // 추가: [관리자] 쇼핑몰 심사 승인(ACTIVE)·정지(SUSPENDED)
    @PatchMapping("/shops/{shopUuid}/status")
    public ResponseEntity<InternalShopResponse> changeStatus(
            @PathVariable String shopUuid,
            @Valid @RequestBody InternalShopStatusRequest request
    ) {
        return ResponseEntity.ok(shopService.changeStatusByAdmin(shopUuid, request.shopStatus()));
    }

    // 추가: [관리자] 사업자 인증 결과 반영 (VERIFIED / REJECTED + 반려 사유)
    @PatchMapping("/shops/{shopUuid}/business-info/verification")
    public ResponseEntity<ShopBusinessInfoResponse> applyVerificationResult(
            @PathVariable String shopUuid,
            @Valid @RequestBody InternalVerificationResultRequest request
    ) {
        return ResponseEntity.ok(shopBusinessInfoService.applyVerificationResult(shopUuid, request));
    }
}
