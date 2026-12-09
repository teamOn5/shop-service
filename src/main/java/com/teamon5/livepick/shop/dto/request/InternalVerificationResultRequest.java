package com.teamon5.livepick.shop.dto.request;

import com.teamon5.livepick.shop.model.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// [내부] 관리자 사업자 인증 결과 반영 요청 (반려일 때만 사유 필수)
public record InternalVerificationResultRequest(

        @NotNull(message = "인증 결과는 필수입니다.")
        VerificationStatus verificationStatus,

        @Size(max = 500, message = "반려 사유는 500자 이하여야 합니다.")
        String rejectionReason
) {
}
