package com.teamon5.livepick.shop.storage;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

// S3 임시 URL 발급 (실제 AWS 호출 없이 서명만 로컬에서 계산)
class S3MediaStorageTest {

    private static final String BUCKET = "test-bucket";
    private static final String KEY = "shop/logo/11111111-1111-1111-1111-111111111111.png";

    private S3Presigner presigner;

    @AfterEach
    void tearDown() {
        if (presigner != null) {
            presigner.close();
        }
    }

    @Test
    void 자격_증명이_있으면_PUT_업로드_URL에_버킷_경로_만료시간_서명이_들어간다() {
        // 테스트 전용 가짜 키 (서명 계산만 하고 AWS로 보내지 않음)
        S3MediaStorage storage = storageWith(StaticCredentialsProvider.create(
                AwsBasicCredentials.create("TESTACCESSKEY", "test-secret")));

        String url = storage.createUploadUrl(KEY, "image/png", Duration.ofSeconds(300));

        URI uri = URI.create(url);
        assertThat(uri.getHost()).startsWith(BUCKET + ".s3.");
        assertThat(uri.getPath()).isEqualTo("/" + KEY);
        assertThat(uri.getQuery()).contains("X-Amz-Expires=300").contains("X-Amz-Signature=");
        // 서명에 Content-Type이 포함돼 프론트가 PUT할 때 같은 값을 보내야 함
        assertThat(uri.getQuery()).contains("X-Amz-SignedHeaders=content-type;host");
    }

    @Test
    void 자격_증명을_못_찾으면_500이_아니라_파일_저장소_오류다() {
        // DEV 컨테이너에 AWS 자격 증명이 없을 때와 같은 상황
        S3MediaStorage storage = storageWith(() -> {
            throw SdkClientException.create("Unable to load credentials from any of the providers in the chain");
        });

        assertThatThrownBy(() -> storage.createUploadUrl(KEY, "image/png", Duration.ofSeconds(300)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.MEDIA_STORAGE_ERROR);
        assertThatThrownBy(() -> storage.createViewUrl(KEY, Duration.ofSeconds(600)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.MEDIA_STORAGE_ERROR);
    }

    private S3MediaStorage storageWith(AwsCredentialsProvider credentialsProvider) {
        presigner = S3Presigner.builder()
                .region(Region.AP_NORTHEAST_2)
                .credentialsProvider(credentialsProvider)
                .build();
        S3MediaStorage storage = new S3MediaStorage(mock(S3Client.class), presigner);
        ReflectionTestUtils.setField(storage, "bucket", BUCKET);
        return storage;
    }
}
