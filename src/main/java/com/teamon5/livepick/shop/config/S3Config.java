package com.teamon5.livepick.shop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

// S3 연결 설정
// 액세스 키는 지정하지 않음 → AWS SDK 기본 방식(환경변수, ~/.aws 프로필, EC2 IAM Role 순)으로 읽음
@Configuration
public class S3Config {

    @Value("${shop.media.s3.region}")
    private String region;

    static final String DEFAULT_REGION = "ap-northeast-2";

    // 추가: 배포 환경변수 AWS_S3_REGION이 빈 값으로 들어오면(Secret 미등록) Region.of("")가 예외를 던져 서버 전체가 안 뜸
    // → 빈 값이면 팀 기본 리전 사용 (yaml 기본값과 같음)
    static Region resolveRegion(String region) {
        return Region.of(StringUtils.hasText(region) ? region.trim() : DEFAULT_REGION);
    }

    @Bean(destroyMethod = "close")
    public S3Client s3Client() {
        return S3Client.builder()
                .region(resolveRegion(region))
                .build();
    }

    @Bean(destroyMethod = "close")
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .region(resolveRegion(region))
                .build();
    }
}
