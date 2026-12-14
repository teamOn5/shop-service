package com.teamon5.livepick.shop.storage;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Optional;

// S3 저장소 (비공개 버킷 + Presigned URL)
// 액세스 키는 코드·설정 파일에 두지 않고 환경변수(AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)에서 자동으로 읽음
@Slf4j
@Component
@RequiredArgsConstructor
public class S3MediaStorage implements MediaStorage {

    private static final int NOT_FOUND = 404;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${shop.media.s3.bucket}")
    private String bucket;

    // 업로드용 임시 URL 발급 (서명한 Content-Type과 프론트가 PUT할 때 보내는 Content-Type이 같아야 함)
    @Override
    public String createUploadUrl(String objectKey, String contentType, Duration expiration) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(expiration)
                .putObjectRequest(putObjectRequest)
                .build();

        // [수정 2026-12-10] 기존: return s3Presigner.presignPutObject(presignRequest).url().toString();
        // 이유: AWS 자격 증명을 못 찾으면(SdkClientException) 그대로 터져 500(COMMON5000)이 됨 (DEV upload-url 500)
        //       live-service(S3MediaStorageClient)처럼 SDK 오류는 파일 저장소 오류(SHOP5020)로 바꿔 원인을 알 수 있게 함
        try {
            return s3Presigner.presignPutObject(presignRequest).url().toString();
        } catch (SdkException e) {
            log.error("S3 업로드 URL 발급 실패 objectKey={} cause={}", objectKey, e.getMessage());
            throw new BusinessException(ShopErrorCode.MEDIA_STORAGE_ERROR, e);
        }
    }

    // 조회용 임시 URL 발급 (버킷은 비공개라 고정 URL이 없음)
    @Override
    public String createViewUrl(String objectKey, Duration expiration) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(expiration)
                .getObjectRequest(getObjectRequest)
                .build();

        // [수정 2026-12-10] 기존: return s3Presigner.presignGetObject(presignRequest).url().toString();
        // 이유: 업로드 URL과 같음 (자격 증명 없으면 500) → 파일 저장소 오류(SHOP5020)로 변환
        try {
            return s3Presigner.presignGetObject(presignRequest).url().toString();
        } catch (SdkException e) {
            log.error("S3 조회 URL 발급 실패 objectKey={} cause={}", objectKey, e.getMessage());
            throw new BusinessException(ShopErrorCode.MEDIA_STORAGE_ERROR, e);
        }
    }

    // HeadObject로 파일이 실제로 있는지, 크기·형식이 무엇인지 확인
    @Override
    public Optional<StoredObject> findObject(String objectKey) {
        HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .build();

        try {
            HeadObjectResponse response = s3Client.headObject(headObjectRequest);

            return Optional.of(new StoredObject(response.contentLength(), response.contentType()));
        } catch (NoSuchKeyException e) {
            return Optional.empty();
        } catch (S3Exception e) {
            if (e.statusCode() == NOT_FOUND) {
                return Optional.empty();
            }

            throw new BusinessException(ShopErrorCode.MEDIA_STORAGE_ERROR, e);
        } catch (SdkException e) {
            throw new BusinessException(ShopErrorCode.MEDIA_STORAGE_ERROR, e);
        }
    }
}
