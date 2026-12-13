
package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopNoticeModel;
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
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopNotice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notice_id", nullable = false)
    private Long noticeId;

    @Column(name = "notice_uuid", nullable = false, length = 36)
    private String noticeUuid;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "notice_title", nullable = false, length = 200)
    private String noticeTitle;

    @Column(name = "notice_content", nullable = false, columnDefinition = "TEXT")
    private String noticeContent;

    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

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

    public static ShopNotice from(ShopNoticeModel noticeModel) {
        return ShopNotice.builder()
                .noticeId(noticeModel.getNoticeId())
                .noticeUuid(noticeModel.getNoticeUuid())
                .shopId(noticeModel.getShopId())
                .noticeTitle(noticeModel.getNoticeTitle())
                .noticeContent(noticeModel.getNoticeContent())
                .isPinned(noticeModel.getIsPinned())
                .publishedAt(noticeModel.getPublishedAt())
                .createdAt(noticeModel.getCreatedAt())
                .updatedAt(noticeModel.getUpdatedAt())
                .deletedAt(noticeModel.getDeletedAt())
                .build();
    }

    public ShopNoticeModel toModel() {
        return ShopNoticeModel.builder()
                .noticeId(noticeId)
                .noticeUuid(noticeUuid)
                .shopId(shopId)
                .noticeTitle(noticeTitle)
                .noticeContent(noticeContent)
                .isPinned(isPinned)
                .publishedAt(publishedAt)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (noticeUuid == null) {
            noticeUuid = UUID.randomUUID().toString();
        }

        if (isPinned == null) {
            isPinned = false;
        }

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
