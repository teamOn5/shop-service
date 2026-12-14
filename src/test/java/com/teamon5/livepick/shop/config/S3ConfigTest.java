package com.teamon5.livepick.shop.config;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;

import static org.assertj.core.api.Assertions.assertThat;

// 리전 환경변수가 비어 있어도 서버가 뜨도록 기본 리전을 쓰는지 확인
class S3ConfigTest {

    @Test
    void 리전이_있으면_그대로_사용한다() {
        assertThat(S3Config.resolveRegion("us-east-1")).isEqualTo(Region.US_EAST_1);
    }

    @Test
    void 리전이_비어있으면_기본_리전을_사용한다() {
        assertThat(S3Config.resolveRegion("")).isEqualTo(Region.AP_NORTHEAST_2);
        assertThat(S3Config.resolveRegion("  ")).isEqualTo(Region.AP_NORTHEAST_2);
        assertThat(S3Config.resolveRegion(null)).isEqualTo(Region.AP_NORTHEAST_2);
    }
}
