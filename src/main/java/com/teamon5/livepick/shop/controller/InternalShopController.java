package com.teamon5.livepick.shop.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 다른 서비스가 FeignClient로 호출하는 내부 API (Gateway로 외부에 노출하지 않음)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/internal")
public class InternalShopController {

    private final ShopService shopService;

    // 쇼핑몰 식별자와 운영 상태 조회
    @GetMapping("/shops/{shopUuid}")
    public ResponseEntity<ApiResponse<InternalShopResponse>> getShop(@PathVariable String shopUuid) {
        return ApiResponses.ok(shopService.getShopForInternal(shopUuid));
    }
}