package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 쇼핑몰 개설 신청 (쇼핑몰 기본 정보 + 사업자 정보)
// 파일 ID는 업로드 완료 API에서 받은 mediaId
public record ShopCreateRequest(

        @NotBlank(message = "쇼핑몰 이름은 필수입니다.")
        @Size(max = 100, message = "쇼핑몰 이름은 100자 이하로 입력해 주세요.")
        String shopName,

        @NotBlank(message = "쇼핑몰 URL은 필수입니다.")
        @Pattern(regexp = SHOP_URL_PATTERN, message = "쇼핑몰 URL은 영문 소문자·숫자·하이픈(-)으로 3~30자 입력해 주세요.")
        String shopUrl,

        @Size(max = 1000, message = "쇼핑몰 소개는 1000자 이하로 입력해 주세요.")
        String shopDescription,

        @Size(max = 30, message = "고객센터 전화번호는 30자 이하로 입력해 주세요.")
        String customerServicePhone,

        @Email(message = "고객센터 이메일 형식이 올바르지 않습니다.")
        @Size(max = 255, message = "고객센터 이메일은 255자 이하로 입력해 주세요.")
        String customerServiceEmail,

        @Size(max = 500, message = "쇼핑몰 주소는 500자 이하로 입력해 주세요.")
        String shopAddress,

        @Size(max = 36, message = "로고 파일 ID 형식이 올바르지 않습니다.")
        String logoMediaId,

        @Size(max = 36, message = "배너 파일 ID 형식이 올바르지 않습니다.")
        String bannerMediaId,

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

        @NotBlank(message = "사업자등록증 사본은 필수입니다.")
        @Size(max = 36, message = "사업자등록증 파일 ID 형식이 올바르지 않습니다.")
        String businessCertificateMediaId,

        @Size(max = 36, message = "통신판매업 신고증 파일 ID 형식이 올바르지 않습니다.")
        String salesLicenseMediaId
) {

    // 쇼핑몰 URL 규칙 (프론트와 동일): 영문 소문자·숫자·하이픈, 3~30자, 하이픈으로 시작·끝 불가
    public static final String SHOP_URL_PATTERN = "^[a-z0-9][a-z0-9-]{1,28}[a-z0-9]$";
}
