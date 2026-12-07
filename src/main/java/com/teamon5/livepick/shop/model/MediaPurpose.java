package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;

import java.util.Map;

// 쇼핑몰 서비스에서 올릴 수 있는 파일 용도 (shop_media.media_type)
// 용도마다 S3 저장 경로(shop/ 하위), 허용 형식, 최대 크기가 다름
public enum MediaPurpose {

    SHOP_LOGO("shop/logo", 5L * 1024 * 1024, Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/svg+xml", "svg"
    )),
    SHOP_BANNER("shop/banner", 10L * 1024 * 1024, Map.of(
            "image/png", "png",
            "image/jpeg", "jpg"
    )),
    BUSINESS_CERTIFICATE("shop/business-certificate", 10L * 1024 * 1024, Map.of(
            "application/pdf", "pdf",
            "image/png", "png",
            "image/jpeg", "jpg"
    )),
    SALES_LICENSE("shop/sales-license", 10L * 1024 * 1024, Map.of(
            "application/pdf", "pdf",
            "image/png", "png",
            "image/jpeg", "jpg"
    ));

    private final String directory;
    private final long maxFileSize;
    // 허용하는 MIME 타입 → 저장할 확장자
    private final Map<String, String> allowedContentTypes;

    MediaPurpose(String directory, long maxFileSize, Map<String, String> allowedContentTypes) {
        this.directory = directory;
        this.maxFileSize = maxFileSize;
        this.allowedContentTypes = allowedContentTypes;
    }

    public String getDirectory() {
        return directory;
    }

    public long getMaxFileSize() {
        return maxFileSize;
    }

    // 업로드 요청한 파일 형식·크기가 이 용도에서 허용되는지 확인
    public void validate(String contentType, long fileSize) {
        if (!allowedContentTypes.containsKey(contentType)) {
            throw new BusinessException(ShopErrorCode.MEDIA_TYPE_NOT_ALLOWED);
        }

        if (fileSize <= 0 || fileSize > maxFileSize) {
            throw new BusinessException(ShopErrorCode.MEDIA_SIZE_EXCEEDED, "파일 크기는 " + (maxFileSize / 1024 / 1024) + "MB 이하여야 합니다.");
        }
    }

    // MIME 타입에 맞는 확장자 (원본 파일명의 확장자는 믿지 않음)
    public String extensionOf(String contentType) {
        return allowedContentTypes.get(contentType);
    }
}
