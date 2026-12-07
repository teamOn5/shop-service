package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopNoticeModel {

    private Long noticeId;
    private String noticeUuid;
    private Long shopId;
    private String noticeTitle;
    private String noticeContent;
    private Boolean isPinned;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    // 공지 등록 (등록 즉시 게시)
    public static ShopNoticeModel create(Long shopId, String noticeTitle, String noticeContent, Boolean isPinned) {
        validateTitleAndContent(noticeTitle, noticeContent);

        return ShopNoticeModel.builder()
                .shopId(shopId)
                .noticeTitle(noticeTitle)
                .noticeContent(noticeContent)
                .isPinned(Boolean.TRUE.equals(isPinned))
                .publishedAt(LocalDateTime.now())
                .build();
    }

    // 공지 수정
    public void update(String noticeTitle, String noticeContent, Boolean isPinned) {
        validateNotDeleted();
        validateTitleAndContent(noticeTitle, noticeContent);

        this.noticeTitle = noticeTitle;
        this.noticeContent = noticeContent;
        this.isPinned = Boolean.TRUE.equals(isPinned);
    }

    // 공지 삭제 (실제 삭제 대신 삭제 일시 기록)
    public void delete() {
        validateNotDeleted();

        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private void validateNotDeleted() {
        if (isDeleted()) {
            throw new BusinessException(ShopErrorCode.NOTICE_DELETED);
        }
    }

    private static void validateTitleAndContent(String noticeTitle, String noticeContent) {
        if (noticeTitle == null || noticeTitle.isBlank()) {
            throw new BusinessException(ShopErrorCode.NOTICE_TITLE_REQUIRED);
        }

        if (noticeContent == null || noticeContent.isBlank()) {
            throw new BusinessException(ShopErrorCode.NOTICE_CONTENT_REQUIRED);
        }
    }
}
