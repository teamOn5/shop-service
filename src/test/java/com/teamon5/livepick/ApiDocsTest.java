package com.teamon5.livepick;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

// 게이트웨이 Swagger(/service-docs/shop-service/v3/api-docs)가 읽는 경로가 열리는지 확인한다.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiDocsTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void API_문서를_제공한다() throws Exception {
		mockMvc.perform(get("/api/shop/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.openapi").exists())
				.andExpect(jsonPath("$.paths").isNotEmpty());
	}

	// 추가: 문서 인터페이스(controller/docs) 설명이 실제 문서에 반영되는지 확인
	@Test
	void 판매자_API는_X_Account_Id_필수_헤더와_설명을_문서에_보여준다() throws Exception {
		mockMvc.perform(get("/api/shop/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Shop Service API"))
				// [변경 2026-12-10] 기존 기대값: summary "SHOP-02 쇼핑몰 정보 조회 (판매자)", 태그 "Internal - Shop", 설명 "OWNER 전용"
				// Swagger 문구를 코드를 모르는 사람도 읽기 쉽게 바꿈 (기능 번호·영문 태그·내부 용어 제거)
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}'].get.summary").value("쇼핑몰 정보 조회"))
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}'].get.tags[0]").value("판매자 쇼핑몰 관리"))
				.andExpect(jsonPath("$.paths['/api/v1/shop/subscriptions/me'].get.tags[0]").value("쇼핑몰 구독"))
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}'].get.parameters[?(@.name == 'X-Account-Id')].in").value("header"))
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}'].get.parameters[?(@.name == 'X-Account-Id')].required").value(true))
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}'].get.parameters.length()").value(2))
				.andExpect(jsonPath("$.paths['/api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions'].get.tags[0]").value("내부 쇼핑몰 API"))
				.andExpect(jsonPath("$.paths['/api/v1/seller/shop/{shopUuid}/members'].get.description").value(org.hamcrest.Matchers.containsString("쇼핑몰 주인(OWNER)만")));
	}
}
