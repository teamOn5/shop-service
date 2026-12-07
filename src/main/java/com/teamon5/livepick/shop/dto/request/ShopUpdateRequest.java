package com.teamon5.livepick.shop.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 수정: 부분 수정(PATCH) 요청 - 보내지 않은 값(null)은 기존 값 유지, 빈 문자열("")은 값 비우기
public record ShopUpdateRequest(

        // 수정: 이름은 안 보내면 기존 이름 유지, 보낼 때는 공백만 있으면 안 됨
        @Pattern(regexp = "(?s).*\\S.*", message = "쇼핑몰 이름은 비워둘 수 없습니다.")
        @Size(max = 100, message = "쇼핑몰 이름은 100자 이하로 입력해 주세요.")
        String shopName,

        String shopDescription,

        // 수정: 개설 신청과 같은 URL 규칙 적용 (빈 문자열은 URL 삭제)
        @Pattern(regexp = "^$|" + ShopCreateRequest.SHOP_URL_PATTERN,
                message = "쇼핑몰 URL은 영문 소문자·숫자·하이픈(-)으로 3~30자 입력해 주세요.")
        String shopUrl,

        @Size(max = 500, message = "쇼핑몰 주소는 500자 이하로 입력해 주세요.")
        String shopAddress,

        // 추가: 로고·배너 - 업로드 완료 응답의 mediaId (null: 기존 이미지 유지, "": 이미지 삭제)
        @Size(max = 36, message = "로고 파일 ID 형식이 올바르지 않습니다.")
        String logoMediaId,

        @Size(max = 36, message = "배너 파일 ID 형식이 올바르지 않습니다.")
        String bannerMediaId
) {
}
