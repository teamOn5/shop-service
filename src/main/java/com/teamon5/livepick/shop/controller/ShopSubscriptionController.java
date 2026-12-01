package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.response.ShopSubscriberResponse;
import com.teamon5.livepick.shop.dto.response.ShopSubscriptionResponse;
import com.teamon5.livepick.shop.service.ShopSubscriptionService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shops/{shopUuid}/subscriptions")
public class ShopSubscriptionController {

    // 로그인한 사용자 UUID를 전달받는 헤더 (로그인 담당자와 헤더 이름 확정 시 변경)
    private static final String USER_UUID_HEADER = "X-User-UUID";

    private final ShopSubscriptionService shopSubscriptionService;

    // SHOP-24 쇼핑몰 구독 회원 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<PagedModel<ShopSubscriberResponse>> getSubscribers(
            @PathVariable String shopUuid,
            // 수정: 잘못된 page, size 요청은 서비스까지 가지 않고 400(Bad Request)으로 응답
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopSubscriptionService.getSubscribers(shopUuid, page, size)));
    }

    // 쇼핑몰 구독 (구독자는 요청 본문이 아니라 로그인 정보에서 꺼냄)
    @PostMapping
    public ResponseEntity<ShopSubscriptionResponse> subscribe(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        return ResponseEntity.ok(shopSubscriptionService.subscribe(shopUuid, userUuid));
    }

    // 쇼핑몰 구독 해지
    @DeleteMapping
    public ResponseEntity<ShopSubscriptionResponse> unsubscribe(
            @PathVariable String shopUuid,
            @RequestHeader(USER_UUID_HEADER) String userUuid
    ) {
        return ResponseEntity.ok(shopSubscriptionService.unsubscribe(shopUuid, userUuid));
    }
}
