package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopCategoryUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCategoryResponse;
import com.teamon5.livepick.shop.service.ShopCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shops/{shopUuid}/categories")
public class ShopCategoryController {

    private final ShopCategoryService shopCategoryService;

    // SHOP-08 쇼핑몰 카테고리 조회
    @GetMapping
    public ResponseEntity<ShopCategoryResponse> getCategories(@PathVariable String shopUuid) {
        return ResponseEntity.ok(shopCategoryService.getCategories(shopUuid));
    }

    // SHOP-09 쇼핑몰 대표 카테고리 설정 (최대 3개, 전달한 목록으로 교체)
    @PutMapping
    public ResponseEntity<ShopCategoryResponse> updateCategories(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopCategoryUpdateRequest request
    ) {
        return ResponseEntity.ok(shopCategoryService.updateCategories(shopUuid, request));
    }
}
