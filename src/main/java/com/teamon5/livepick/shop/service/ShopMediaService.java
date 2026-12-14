package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.MediaUploadUrlRequest;
import com.teamon5.livepick.shop.dto.response.MediaCompleteResponse;
import com.teamon5.livepick.shop.dto.response.MediaUploadUrlResponse;
import com.teamon5.livepick.shop.model.MediaPurpose;

public interface ShopMediaService {

    // 파일 업로드 URL 발급
    MediaUploadUrlResponse issueUploadUrl(String userUuid, MediaUploadUrlRequest request);

    // 파일 업로드 완료 (S3에서 실제 파일 확인 후 저장)
    MediaCompleteResponse completeUpload(String userUuid, String uploadId);

    // 쇼핑몰·사업자 정보에 연결할 파일 확인 후 내부 미디어 ID 반환
    // (업로드 완료, 용도 일치, 요청한 사람이 올린 파일인지 확인)
    Long getAttachableMediaId(String mediaUuid, String userUuid, MediaPurpose purpose);

    // 연결된 파일의 조회용 임시 URL (파일이 없으면 null)
    String getViewUrl(Long mediaId);

    // 연결된 파일의 S3 objectKey (만료되지 않는 값이라 이벤트에 담을 때 사용, 파일이 없으면 null)
    String getObjectKey(Long mediaId);

    // S3 objectKey로 조회용 임시 URL 발급 (Read DB처럼 objectKey만 저장한 곳에서 사용, 키가 없으면 null)
    String getViewUrlByObjectKey(String objectKey);

    // 공개 이미지(로고·배너)의 S3 임시 URL (GET /api/v1/shop/media/{mediaId}가 이 주소로 리다이렉트)
    // 없는 파일, 업로드가 끝나지 않은 파일, 사업자 서류는 MEDIA_NOT_FOUND
    String getDownloadUrl(String mediaUuid);
}
