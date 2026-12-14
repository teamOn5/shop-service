package com.teamon5.livepick.shop.dto.response;

import java.util.Map;

// 파일 업로드 URL 발급 응답
// 프론트는 uploadUrl로 파일을 직접 PUT하고(requiredHeaders 그대로 사용), 성공하면 uploadId로 완료 요청
public record MediaUploadUrlResponse(
        String uploadId,
        String uploadUrl,
        String mediaKey,
        long expiresIn,
        Map<String, String> requiredHeaders
) {
}
