package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.service.ShopMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

// 쇼핑몰 로고·배너 조회 (비로그인 가능). 응답 본문 없이 S3 임시 URL로 302
@Tag(name = "쇼핑몰 미디어 조회")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shop/media")
public class ShopMediaDownloadController {

    private final ShopMediaService shopMediaService;

    @Operation(summary = "로고·배너 이미지 (S3 임시 URL로 리다이렉트)")
    @GetMapping("/{mediaId}")
    public ResponseEntity<Void> download(@PathVariable String mediaId) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(shopMediaService.getDownloadUrl(mediaId)))
                .cacheControl(CacheControl.noStore())
                .build();
    }
}
