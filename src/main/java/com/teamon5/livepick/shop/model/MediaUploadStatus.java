package com.teamon5.livepick.shop.model;

// 파일 업로드 상태 (shop_media.upload_status)
public enum MediaUploadStatus {

    // 업로드 URL만 발급된 상태 (아직 S3에 파일이 있는지 확인 전)
    PENDING,
    // S3에 실제 파일이 있는 것을 확인한 상태 (쇼핑몰에 연결 가능)
    COMPLETED
}
