package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.controller.docs.SellerShopMediaControllerDocs;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shop.dto.request.MediaUploadUrlRequest;
import com.teamon5.livepick.shop.dto.response.MediaCompleteResponse;
import com.teamon5.livepick.shop.dto.response.MediaUploadUrlResponse;
import com.teamon5.livepick.shop.service.ShopMediaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 판매자 파일 업로드 API (쇼핑몰 로고·배너, 사업자 서류)
// 쇼핑몰 개설 신청 전에도 올려야 하므로 특정 쇼핑몰 경로가 아닌 /seller/shops/media 아래에 둠
// 흐름: 업로드 URL 발급 → 프론트가 S3에 직접 PUT → 완료 요청 → mediaId를 쇼핑몰·사업자 정보 수정 요청에 넣기
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/shops/media")
public class SellerShopMediaController implements SellerShopMediaControllerDocs {

    // 로그인 계정 ID 헤더: Gateway가 JWT sub(auth 계정 UUID)를 꺼내 넣어 줌 (DB의 user_uuid 계열 컬럼 값과 같은 값)
    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    private final ShopMediaService shopMediaService;

    // 파일 업로드 URL 발급
    @PostMapping("/upload-url")
    public ResponseEntity<ApiResponse<MediaUploadUrlResponse>> issueUploadUrl(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @Valid @RequestBody MediaUploadUrlRequest request
    ) {
        return ApiResponses.ok(shopMediaService.issueUploadUrl(userUuid, request));
    }

    // 파일 업로드 완료 (본문 없음, 발급받은 uploadId만 경로에 전달)
    @PostMapping("/{uploadId}/complete")
    public ResponseEntity<ApiResponse<MediaCompleteResponse>> completeUpload(
            @RequestHeader(ACCOUNT_ID_HEADER) String userUuid,
            @PathVariable String uploadId
    ) {
        return ApiResponses.ok(shopMediaService.completeUpload(userUuid, uploadId));
    }
}
