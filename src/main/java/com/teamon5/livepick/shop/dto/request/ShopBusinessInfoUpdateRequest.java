package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopBusinessInfoUpdateRequest(

        @NotBlank(message = "사업자 등록 번호는 필수입니다.")
        @Size(max = 30, message = "사업자 등록 번호는 30자 이하로 입력해 주세요.")
        String businessNumber,

        @NotBlank(message = "상호명은 필수입니다.")
        @Size(max = 100, message = "상호명은 100자 이하로 입력해 주세요.")
        String businessName,

        @NotBlank(message = "대표자명은 필수입니다.")
        @Size(max = 100, message = "대표자명은 100자 이하로 입력해 주세요.")
        String representativeName,

        @NotBlank(message = "사업자 주소는 필수입니다.")
        @Size(max = 500, message = "사업자 주소는 500자 이하로 입력해 주세요.")
        String businessAddress,

        @Size(max = 100, message = "통신판매업 신고 번호는 100자 이하로 입력해 주세요.")
        String ecommerceLicenseNumber,

        // 추가: 사업자등록증·통신판매업 신고증 - 업로드 완료 응답의 mediaId (null: 기존 파일 유지, "": 파일 삭제)
        @Size(max = 36, message = "사업자등록증 파일 ID 형식이 올바르지 않습니다.")
        String businessCertificateMediaId,

        @Size(max = 36, message = "통신판매업 신고증 파일 ID 형식이 올바르지 않습니다.")
        String salesLicenseMediaId
) {
}
