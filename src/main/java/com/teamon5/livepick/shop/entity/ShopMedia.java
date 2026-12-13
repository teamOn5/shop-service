
package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.MediaUploadStatus;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

// DB 명세에 없는 shop_id, sort_order, is_representative, deleted_at 컬럼은 사용하지 않음
@Entity
@Table(
        name = "shop_media",
        indexes = @Index(name = "idx_shop_media_media_uuid", columnList = "media_uuid")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "media_id", nullable = false)
    private Long mediaId;

    @Column(name = "media_uuid", nullable = false, length = 36)
    private String mediaUuid;

    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    @Column(name = "stored_name", nullable = false, length = 255)
    private String storedName;

    // S3 objectKey 저장 (예: shop/logo/{uuid}.png)
    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    // 비공개 버킷이므로 고정 URL 대신 조회 시 임시 URL 발급
    @Column(name = "file_url", length = 1000)
    private String fileUrl;

    @Column(name = "file_extension", length = 20)
    private String fileExtension;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    // 업로드 용도 (SHOP_LOGO, SHOP_BANNER, BUSINESS_CERTIFICATE, SALES_LICENSE)
    @Column(name = "media_type", nullable = false, length = 30)
    private String mediaType;

    // 검증된 MIME 타입
    @Column(name = "content_type", length = 100)
    private String contentType;

    // 업로드 상태 (PENDING: URL 발급, COMPLETED: S3 업로드 확인 완료)
    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", length = 30)
    private MediaUploadStatus uploadStatus;

    // 업로드한 사용자
    @Column(name = "uploader_user_uuid", length = 36)
    private String uploaderUserUuid;

    // 업로드 URL 만료 일시
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private ShopMedia(
            Long mediaId,
            String mediaUuid,
            String originalName,
            String storedName,
            String filePath,
            String fileUrl,
            String fileExtension,
            Long fileSize,
            String mediaType,
            String contentType,
            MediaUploadStatus uploadStatus,
            String uploaderUserUuid,
            LocalDateTime expiresAt,
            LocalDateTime createdAt
    ) {
        this.mediaId = mediaId;
        this.mediaUuid = mediaUuid;
        this.originalName = originalName;
        this.storedName = storedName;
        this.filePath = filePath;
        this.fileUrl = fileUrl;
        this.fileExtension = fileExtension;
        this.fileSize = fileSize;
        this.mediaType = mediaType;
        this.contentType = contentType;
        this.uploadStatus = uploadStatus;
        this.uploaderUserUuid = uploaderUserUuid;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    public static ShopMedia from(ShopMediaModel mediaModel) {
        return ShopMedia.builder()
                .mediaId(mediaModel.getMediaId())
                .mediaUuid(mediaModel.getMediaUuid())
                .originalName(mediaModel.getOriginalName())
                .storedName(mediaModel.getStoredName())
                .filePath(mediaModel.getFilePath())
                .fileUrl(mediaModel.getFileUrl())
                .fileExtension(mediaModel.getFileExtension())
                .fileSize(mediaModel.getFileSize())
                .mediaType(mediaModel.getMediaType())
                .contentType(mediaModel.getContentType())
                .uploadStatus(mediaModel.getUploadStatus())
                .uploaderUserUuid(mediaModel.getUploaderUserUuid())
                .expiresAt(mediaModel.getExpiresAt())
                .createdAt(mediaModel.getCreatedAt())
                .build();
    }

    public ShopMediaModel toModel() {
        return ShopMediaModel.builder()
                .mediaId(mediaId)
                .mediaUuid(mediaUuid)
                .originalName(originalName)
                .storedName(storedName)
                .filePath(filePath)
                .fileUrl(fileUrl)
                .fileExtension(fileExtension)
                .fileSize(fileSize)
                .mediaType(mediaType)
                .contentType(contentType)
                .uploadStatus(uploadStatus)
                .uploaderUserUuid(uploaderUserUuid)
                .expiresAt(expiresAt)
                .createdAt(createdAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (mediaUuid == null) {
            mediaUuid = UUID.randomUUID().toString();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
