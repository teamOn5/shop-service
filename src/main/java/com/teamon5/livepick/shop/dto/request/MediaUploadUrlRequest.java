package com.teamon5.livepick.shop.dto.request;

import com.teamon5.livepick.shop.model.MediaPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// 파일 업로드 URL 발급 요청 (파일 형식·크기는 용도별 기준으로 서버에서 다시 검증)
public record MediaUploadUrlRequest(

        @NotBlank(message = "원본 파일명은 필수입니다.")
        @Size(max = 255, message = "파일명은 255자 이하여야 합니다.")
        String originalFileName,

        @NotBlank(message = "파일 형식은 필수입니다.")
        String contentType,

        @Positive(message = "파일 크기는 0보다 커야 합니다.")
        long fileSize,

        @NotNull(message = "업로드 용도는 필수입니다.")
        MediaPurpose purpose
) {
}
