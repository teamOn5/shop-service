package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.ShopNoticeModel;

import java.time.LocalDateTime;

public record ShopNoticeResponse(
        String noticeUuid,
        String noticeTitle,
        String noticeContent,
        Boolean isPinned,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ShopNoticeResponse from(ShopNoticeModel noticeModel) {
        return new ShopNoticeResponse(
                noticeModel.getNoticeUuid(),
                noticeModel.getNoticeTitle(),
                noticeModel.getNoticeContent(),
                noticeModel.getIsPinned(),
                noticeModel.getPublishedAt(),
                noticeModel.getCreatedAt(),
                noticeModel.getUpdatedAt()
        );
    }
}
