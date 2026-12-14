package com.teamon5.livepick.shop.dto.response;

import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopMediaModel;

import java.time.LocalDateTime;

// 파일 업로드 완료 응답
// mediaId를 쇼핑몰 정보 수정(로고·배너), 사업자 정보 수정(서류) 요청에 넣으면 연결됨
// fileUrl은 미리보기용 임시 URL (일정 시간이 지나면 만료되므로 저장하지 말 것)
public record MediaCompleteResponse(
        String mediaId,
        String mediaKey,
        String fileUrl,
        String originalFileName,
        String contentType,
        long fileSize,
        MediaPurpose purpose,
        LocalDateTime createdAt
) {

    public static MediaCompleteResponse from(ShopMediaModel mediaModel, String fileUrl) {
        return new MediaCompleteResponse(
                mediaModel.getMediaUuid(),
                mediaModel.getObjectKey(),
                fileUrl,
                mediaModel.getOriginalName(),
                mediaModel.getContentType(),
                mediaModel.getFileSize(),
                mediaModel.getPurpose(),
                mediaModel.getCreatedAt()
        );
    }
}
