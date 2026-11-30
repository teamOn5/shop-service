package com.teamon5.livepick;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
// 수정: 테스트 실행 시 H2 설정(application-test.yaml)을 사용하도록 test 프로필 적용
@ActiveProfiles("test")
class LivepickApplicationTests {

	@Test
	void contextLoads() {
	}

}
