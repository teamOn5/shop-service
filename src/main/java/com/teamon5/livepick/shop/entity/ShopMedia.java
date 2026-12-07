package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.MediaUploadStatus;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

// 수정: DB 명세에 없는 shop_id, sort_order, is_representative, deleted_at 컬럼 제거
@Entity
// 추가: 업로드 완료 요청은 media_uuid로 찾으므로 조회용 인덱스 (UNIQUE 아님)
@Table(
        name = "shop_media",
        indexes = @Index(name = "idx_shop_media_media_uuid", columnList = "media_uuid")
)
// 수정: 등록일을 JPA Auditing으로 자동 입력
@EntityListeners(AuditingEntityListener.class)
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "media_id", nullable = false)
    private Long mediaId;

    // 수정: DB 명세에 없는 unique 제약 제거
    @Column(name = "media_uuid", nullable = false, length = 36)
    private String mediaUuid;

    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    @Column(name = "stored_name", nullable = false, length = 255)
    private String storedName;

    // S3 objectKey (예: shop/logo/{uuid}.png) - 임시 URL은 저장하지 않음
    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    // 비공개 버킷이라 고정 URL이 없으므로 사용하지 않음 (조회 시 임시 URL 발급)
    @Column(name = "file_url", length = 1000)
    private String fileUrl;

    @Column(name = "file_extension", length = 20)
    private String fileExtension;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    // 업로드 용도 (MediaPurpose: SHOP_LOGO, SHOP_BANNER, BUSINESS_CERTIFICATE, SALES_LICENSE)
    @Column(name = "media_type", nullable = false, length = 30)
    private String mediaType;

    // 추가: 검증된 MIME 타입
    @Column(name = "content_type", length = 100)
    private String contentType;

    // 추가: 업로드 상태 (PENDING: URL 발급만 됨, COMPLETED: S3에서 파일 확인 완료)
    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", length = 30)
    private MediaUploadStatus uploadStatus;

    // 추가: 업로드한 사용자 (다른 사람이 올린 파일을 내 쇼핑몰에 붙이지 못하게 확인)
    @Column(name = "uploader_user_uuid", length = 36)
    private String uploaderUserUuid;

    // 추가: 업로드 URL 만료 일시
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    // 수정: 등록 시 등록일 자동 입력
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정: Model에서 Entity로 변환할 때 사용할 Builder 생성자 추가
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

    // 추가: Model을 Entity로 변환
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

    // 추가: Entity를 Model로 변환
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

        // 수정: 등록일은 JPA Auditing이 입력하므로 직접 설정하는 코드 제거
    }
}
