package com.teamon5.livepick.shop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger 첫 화면 설명: 계정 식별·권한·응답 형식 공통 규칙
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    public OpenAPI shopOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Shop Service API")
                .version("v1")
                .description("""
                        LIVE PICK 쇼핑몰 서비스 API

                        **호출 경로**: 프론트는 항상 Gateway를 거칩니다. Gateway가 JWT를 검증하고 sub(auth 계정 UUID)를 `X-Account-Id` 헤더로 넘깁니다. \
                        프론트는 `X-Account-Id`·`X-User-Id`·`X-User-UUID`를 직접 보내지 않습니다 (보내도 Gateway가 지웁니다).

                        **권한**
                        - 공개: `/api/v1/shop/{shopUuid}` 조회, `/api/v1/shop/list/**`
                        - 로그인: 구독, 내 쇼핑몰 목록, 개설 신청, 초대코드 참여, 파일 업로드
                        - 판매자(쇼핑몰 OWNER·STAFF): `/api/v1/seller/shop/{shopUuid}/**` (응답 `data.sellerRole`로 역할 구분)
                        - OWNER 전용: 구성원 목록, 초대코드 조회·재설정, 직원 삭제
                        - 내부: `/api/v1/internal/**` (서비스 간 호출 전용, Gateway 미노출)

                        **응답 형식**: 외부 API는 common-web `ApiResponse` (`status`, `code`, `message`, `data`, `errors`, `timestamp`). \
                        내부 API는 성공 시 본문만, 실패 시 `ApiResponse` 에러 형식.
                        """));
    }
}
