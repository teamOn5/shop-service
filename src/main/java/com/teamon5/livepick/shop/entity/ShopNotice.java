package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopNoticeModel;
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
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_notice")
// 수정: 등록일과 수정일을 JPA Auditing으로 자동 입력
@EntityListeners(AuditingEntityListener.class)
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

    // 수정: 등록 시 등록일 자동 입력
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정: 등록 및 수정 시 수정일 자동 입력
    @LastModifiedDate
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

    // 수정: Model을 Entity로 변환하는 메서드 추가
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

    // 수정: Entity를 Model로 변환하는 메서드 추가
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

        // 수정: 등록일, 수정일은 JPA Auditing이 입력하므로 직접 설정하는 코드와 @PreUpdate 제거
    }
}
