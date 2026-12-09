package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.ShopListReadControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.response.ShopListReadResponse;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.service.ShopListReadService;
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

// 쇼핑몰 화면용 조회 API (MongoDB Read DB에서 조회만 함)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/list")
public class ShopListReadController implements ShopListReadControllerDocs {

    private final ShopListReadService shopListReadService;

    // 쇼핑몰 목록 조회 (최근 갱신순, 페이지는 0부터, 기본 20개, 운영 상태로 필터 가능)
    @GetMapping
    public ResponseEntity<ApiResponse<PagedModel<ShopListReadResponse>>> getShopListReads(
            @RequestParam(required = false) ShopStatus shopStatus,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ApiResponses.ok(new PagedModel<>(shopListReadService.getShopListReads(shopStatus, page, size)));
    }

    // 쇼핑몰 상세 조회
    // 수정: 내부 숫자 ID 대신 다른 API와 같은 쇼핑몰 UUID로 조회
    @GetMapping("/{shopUuid}")
    public ResponseEntity<ApiResponse<ShopListReadResponse>> getShopListRead(@PathVariable String shopUuid) {
        return ApiResponses.ok(shopListReadService.getShopListRead(shopUuid));
    }
}
