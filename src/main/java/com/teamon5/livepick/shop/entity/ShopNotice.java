package com.teamon5.livepick.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_notice")
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopNotice {

    // 수정: 공지 등록 시 DB가 ID를 자동 증가로 생성하도록 변경
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notice_id", nullable = false)
    private Long noticeId;

    // 수정: DB 명세에 없는 unique 제약 제거
    @Column(name = "notice_uuid", nullable = false, length = 36)
    private String noticeUuid;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "notice_title", nullable = false, length = 200)
    private String noticeTitle;

    @Column(name = "notice_content", nullable = false, columnDefinition = "TEXT")
    private String noticeContent;

    // 수정: 기본값은 @PrePersist에서 설정하므로 필드 초기값 제거
    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // 수정: Model에서 Entity로 변환할 때 사용할 Builder 생성자 추가
    @Builder
    private ShopNotice(
            Long noticeId,
            String noticeUuid,
            Long shopId,
            String noticeTitle,
            String noticeContent,
            Boolean isPinned,
            LocalDateTime publishedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime deletedAt
    ) {
        this.noticeId = noticeId;
        this.noticeUuid = noticeUuid;
        this.shopId = shopId;
        this.noticeTitle = noticeTitle;
        this.noticeContent = noticeContent;
        this.isPinned = isPinned;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (noticeUuid == null) {
            noticeUuid = UUID.randomUUID().toString();
        }

        if (isPinned == null) {
            isPinned = false;
        }

        // 수정: 등록일과 수정일이 같은 시각으로 저장되도록 now 변수 사용
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
