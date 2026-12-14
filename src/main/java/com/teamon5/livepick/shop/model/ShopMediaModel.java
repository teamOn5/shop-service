package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

// 쇼핑몰 미디어 (로고, 배너, 사업자 서류)
// DB에는 임시 URL이 아니라 S3 objectKey(file_path)만 저장하고, 조회할 때마다 임시 URL을 새로 발급
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopMediaModel {

    private Long mediaId;
    private String mediaUuid;
    private String originalName;
    private String storedName;
    private String filePath;
    private String fileUrl;
    private String fileExtension;
    private Long fileSize;
    private String mediaType;
    private String contentType;
    private MediaUploadStatus uploadStatus;
    private String uploaderUserUuid;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    // 업로드 URL 발급 (서버가 UUID로 저장 경로를 만들고, 원본 파일명은 경로에 쓰지 않음)
    public static ShopMediaModel issue(
            MediaPurpose purpose,
            String originalName,
            String contentType,
            long fileSize,
            String uploaderUserUuid,
            LocalDateTime expiresAt
    ) {
        purpose.validate(contentType, fileSize);

        String mediaUuid = UUID.randomUUID().toString();
        String extension = purpose.extensionOf(contentType);
        String storedName = mediaUuid + "." + extension;

        return ShopMediaModel.builder()
                .mediaUuid(mediaUuid)
                .originalName(originalName)
                .storedName(storedName)
                .filePath(purpose.getDirectory() + "/" + storedName)
                .fileExtension(extension)
                .fileSize(fileSize)
                .mediaType(purpose.name())
                .contentType(contentType)
                .uploadStatus(MediaUploadStatus.PENDING)
                .uploaderUserUuid(uploaderUserUuid)
                .expiresAt(expiresAt)
                .build();
    }

    // S3에서 실제 파일을 확인한 뒤 업로드 완료 처리
    public void complete(long actualFileSize, String actualContentType) {
        if (actualFileSize != fileSize) {
            throw new BusinessException(ShopErrorCode.UPLOAD_SIZE_MISMATCH);
        }

        if (!contentType.equals(actualContentType)) {
            throw new BusinessException(ShopErrorCode.UPLOAD_TYPE_MISMATCH);
        }

        this.uploadStatus = MediaUploadStatus.COMPLETED;
    }

    public MediaPurpose getPurpose() {
        return MediaPurpose.valueOf(mediaType);
    }

    // 누구나 볼 수 있는 로고·배너인지
    // DB에 직접 넣은 행은 media_type이 용도 이름과 다를 수 있어 enum으로 바꾸지 않고 문자열로 비교
    public boolean isPublicImage() {
        return MediaPurpose.SHOP_LOGO.name().equals(mediaType)
                || MediaPurpose.SHOP_BANNER.name().equals(mediaType);
    }

    // S3 저장 경로 (objectKey)
    public String getObjectKey() {
        return filePath;
    }

    public boolean isCompleted() {
        return uploadStatus == MediaUploadStatus.COMPLETED;
    }

    public boolean isUploadedBy(String userUuid) {
        return uploaderUserUuid != null && uploaderUserUuid.equals(userUuid);
    }

    public boolean isExpired(LocalDateTime now) {
        return expiresAt != null && now.isAfter(expiresAt);
    }
}
