package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.UserShopControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.service.ShopBusinessInfoService;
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

// 일반 사용자가 쇼핑몰 화면에서 조회하는 API (조회만 가능)
// 수정: 영업·휴업 쇼핑몰만 조회되고, 승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 응답
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/{shopUuid}")
public class UserShopController implements UserShopControllerDocs {

    private final ShopService shopService;
    private final ShopNoticeService shopNoticeService;
    // 추가: 사용자 화면용 사업자 정보 조회
    private final ShopBusinessInfoService shopBusinessInfoService;

    // SHOP-02 쇼핑몰 정보 조회 (고객센터 정보 포함)
    @GetMapping
    public ResponseEntity<ApiResponse<ShopResponse>> getShop(@PathVariable String shopUuid) {
        return ApiResponses.ok(shopService.getShopForUser(shopUuid));
    }

    // 추가: 사업자 정보 조회 (인증 완료된 정보만 공개, 미등록·인증 대기·반려면 data가 null)
    @GetMapping("/business-info")
    public ResponseEntity<ApiResponse<ShopPublicBusinessInfoResponse>> getBusinessInfo(@PathVariable String shopUuid) {
        return ApiResponses.ok(shopBusinessInfoService.getPublicBusinessInfo(shopUuid));
    }

    // SHOP-12 공지 목록 조회 (페이지는 0부터, 기본 20개)
    @GetMapping("/notices")
    public ResponseEntity<ApiResponse<PagedModel<ShopNoticeResponse>>> getNotices(
            @PathVariable String shopUuid,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "페이지 번호는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.") int size
    ) {
        return ApiResponses.ok(new PagedModel<>(shopNoticeService.getNoticesForUser(shopUuid, page, size)));
    }

    // SHOP-14 공지 상세 조회
    @GetMapping("/notices/{noticeUuid}")
    public ResponseEntity<ApiResponse<ShopNoticeResponse>> getNotice(
            @PathVariable String shopUuid,
            @PathVariable String noticeUuid
    ) {
        return ApiResponses.ok(shopNoticeService.getNoticeForUser(shopUuid, noticeUuid));
    }
}