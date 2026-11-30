package com.teamon5.livepick.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "shop_media")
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

    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    @Column(name = "file_url", length = 1000)
    private String fileUrl;

    @Column(name = "file_extension", length = 20)
    private String fileExtension;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "media_type", nullable = false, length = 30)
    private String mediaType;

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
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (mediaUuid == null) {
            mediaUuid = UUID.randomUUID().toString();
        }

        // 수정: 등록일은 JPA Auditing이 입력하므로 직접 설정하는 코드 제거
    }
}
