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
                // [수정 2026-12-10] 코드를 모르는 사람도 읽을 수 있게 첫 화면 설명을 쉬운 말로 바꿈
                .description("""
                        LIVE PICK 쇼핑몰 서비스 API

                        **사용 방법**: 오른쪽 위 Authorize에 로그인 응답의 accessToken을 넣으면 로그인이 필요한 API를 호출할 수 있습니다. \
                        계정 정보는 Gateway가 토큰에서 꺼내 자동으로 넘겨 줍니다.

                        **누가 쓸 수 있나요?**
                        - 누구나: 쇼핑몰 둘러보기, 쇼핑몰 정보·공지 보기
                        - 로그인한 회원: 쇼핑몰 구독, 쇼핑몰 개설 신청, 내 쇼핑몰 목록, 초대코드로 직원 참여, 파일 업로드
                        - 쇼핑몰 주인·직원: 판매자 쇼핑몰 관리, 판매자 공지 관리 (응답의 `sellerRole`로 주인·직원 구분)
                        - 쇼핑몰 주인만: 직원 목록, 초대코드, 직원 내보내기
                        - 서버끼리만: 내부 쇼핑몰 API (프론트 사용 안 함)

                        **응답 형식**: `status`, `code`, `message`, `data`, `errors`, `timestamp`로 이루어진 팀 공통 형식을 씁니다.
                        """));
    }
}
