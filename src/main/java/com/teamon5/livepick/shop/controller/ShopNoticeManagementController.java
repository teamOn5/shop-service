package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.dto.request.ShopNoticeCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopNoticeUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.service.ShopNoticeService;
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

// 오너와 직원이 함께 사용하는 공지 관리 API
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/owner/shop/{shopUuid}/notices", "/api/v1/staff/shop/{shopUuid}/notices"})
public class ShopNoticeManagementController {

    private final ShopNoticeService shopNoticeService;

    // SHOP-12 공지 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping
    public ResponseEntity<PagedModel<ShopNoticeResponse>> getNotices(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(shopNoticeService.getNotices(shopUuid, page, size)));
    }

    // SHOP-13 공지 등록
    @PostMapping
    public ResponseEntity<ShopNoticeResponse> createNotice(
            @PathVariable String shopUuid,
            @Valid @RequestBody ShopNoticeCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shopNoticeService.createNotice(shopUuid, request));
    }

    // SHOP-14 공지 상세 조회
    @GetMapping("/{noticeUuid}")
    public ResponseEntity<ShopNoticeResponse> getNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid
    ) {
        return ResponseEntity.ok(shopNoticeService.getNotice(shopUuid, noticeUuid));
    }

    // SHOP-15 공지 수정
    @PatchMapping("/{noticeUuid}")
    public ResponseEntity<ShopNoticeResponse> updateNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid,
            @Valid @RequestBody ShopNoticeUpdateRequest request
    ) {
        return ResponseEntity.ok(shopNoticeService.updateNotice(shopUuid, noticeUuid, request));
    }

    // SHOP-16 공지 삭제
    @DeleteMapping("/{noticeUuid}")
    public ResponseEntity<Void> deleteNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid
    ) {
        shopNoticeService.deleteNotice(shopUuid, noticeUuid);

        return ResponseEntity.noContent().build();
    }
}
