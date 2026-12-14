package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.MediaUploadUrlRequest;
import com.teamon5.livepick.shop.dto.response.MediaCompleteResponse;
import com.teamon5.livepick.shop.dto.response.MediaUploadUrlResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import com.teamon5.livepick.shop.repository.ShopMediaRepository;
import com.teamon5.livepick.shop.storage.MediaStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;

// 쇼핑몰 미디어 업로드 (S3 Presigned URL 방식)
// 1. 업로드 URL 발급 → 2. 프론트가 S3에 직접 PUT → 3. 완료 요청 시 S3에서 실제 파일 확인 후 저장
@Service
@Transactional(readOnly = true)
public class ShopMediaServiceImpl implements ShopMediaService {


    // 공개 이미지 주소 (live-service의 /api/v1/media/{mediaId}와 같은 리다이렉트 방식)
    static final String DOWNLOAD_PATH = "/api/v1/shop/media/";

    // 공개 이미지의 objectKey: shop/logo/{uuid}.png, shop/banner/{uuid}.jpg
    private static final Pattern PUBLIC_OBJECT_KEY = Pattern.compile(
            "^shop/(?:logo|banner)/([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})\\.[a-z]+$");

    private final ShopMediaRepository shopMediaRepository;
    private final MediaStorage mediaStorage;
    private final Duration uploadUrlExpiration;
    private final Duration viewUrlExpiration;

    public ShopMediaServiceImpl(
            ShopMediaRepository shopMediaRepository,
            MediaStorage mediaStorage,
            @Value("${shop.media.s3.upload-url-expiration-seconds:300}") long uploadUrlExpirationSeconds,
            @Value("${shop.media.s3.view-url-expiration-seconds:600}") long viewUrlExpirationSeconds
    ) {
        this.shopMediaRepository = shopMediaRepository;
        this.mediaStorage = mediaStorage;
        this.uploadUrlExpiration = Duration.ofSeconds(uploadUrlExpirationSeconds);
        this.viewUrlExpiration = Duration.ofSeconds(viewUrlExpirationSeconds);
    }

    // 파일 업로드 URL 발급
    // 쇼핑몰 개설 신청처럼 쇼핑몰이 아직 없을 때도 올려야 하므로 로그인한 사용자면 발급 가능
    // (어느 쇼핑몰에 붙일지는 연결할 때 확인)
    @Override
    @Transactional
    public MediaUploadUrlResponse issueUploadUrl(String userUuid, MediaUploadUrlRequest request) {
        ShopMediaModel mediaModel = ShopMediaModel.issue(
                request.purpose(),
                request.originalFileName(),
                request.contentType(),
                request.fileSize(),
                userUuid,
                LocalDateTime.now().plus(uploadUrlExpiration)
        );

        ShopMediaModel savedMedia = shopMediaRepository.save(mediaModel);
        String uploadUrl = mediaStorage.createUploadUrl(
                savedMedia.getObjectKey(),
                savedMedia.getContentType(),
                uploadUrlExpiration
        );

        return new MediaUploadUrlResponse(
                savedMedia.getMediaUuid(),
                uploadUrl,
                savedMedia.getObjectKey(),
                uploadUrlExpiration.toSeconds(),
                Map.of("Content-Type", savedMedia.getContentType())
        );
    }

    // 파일 업로드 완료
    // 클라이언트가 보내는 파일 정보는 믿지 않고, 발급할 때 저장한 정보와 S3의 실제 파일 정보로 확인
    @Override
    @Transactional
    public MediaCompleteResponse completeUpload(String userUuid, String uploadId) {
        // 완료 버튼을 여러 번 눌러도 한 번만 처리되도록 미디어 행을 잠그고 조회
        ShopMediaModel mediaModel = shopMediaRepository.findByMediaUuidForUpdate(uploadId)
                // 다른 사람의 업로드는 존재 여부도 알려주지 않음
                .filter(media -> media.isUploadedBy(userUuid))
                .orElseThrow(() -> new BusinessException(ShopErrorCode.UPLOAD_NOT_FOUND));

        // 이미 완료된 업로드면 새로 만들지 않고 기존 결과 그대로 응답 (멱등)
        if (mediaModel.isCompleted()) {
            return toCompleteResponse(mediaModel);
        }

        MediaStorage.StoredObject storedObject = mediaStorage.findObject(mediaModel.getObjectKey())
                .orElseThrow(() -> new BusinessException(mediaModel.isExpired(LocalDateTime.now())
                        ? ShopErrorCode.UPLOAD_EXPIRED
                        : ShopErrorCode.UPLOAD_FILE_MISSING));

        mediaModel.complete(storedObject.contentLength(), storedObject.contentType());

        return toCompleteResponse(shopMediaRepository.save(mediaModel));
    }

    // 쇼핑몰·사업자 정보에 연결할 파일 확인
    @Override
    public Long getAttachableMediaId(String mediaUuid, String userUuid, MediaPurpose purpose) {
        ShopMediaModel mediaModel = shopMediaRepository.findByMediaUuid(mediaUuid)
                // 다른 사람이 올린 파일은 연결할 수 없음
                .filter(media -> media.isUploadedBy(userUuid))
                .orElseThrow(() -> new BusinessException(ShopErrorCode.MEDIA_NOT_FOUND));

        if (!mediaModel.isCompleted()) {
            throw new BusinessException(ShopErrorCode.UPLOAD_NOT_COMPLETED);
        }

        if (mediaModel.getPurpose() != purpose) {
            throw new BusinessException(ShopErrorCode.MEDIA_PURPOSE_MISMATCH);
        }

        return mediaModel.getMediaId();
    }

    // 연결된 파일의 조회용 임시 URL (DB에는 objectKey만 있고, URL은 조회할 때마다 새로 발급)
    @Override
    public String getViewUrl(Long mediaId) {
        if (mediaId == null) {
            return null;
        }

        return shopMediaRepository.findByMediaId(mediaId)
                .filter(ShopMediaModel::isCompleted)
                .map(this::viewUrlOf)
                .orElse(null);
    }

    @Override
    public String getDownloadUrl(String mediaUuid) {
        ShopMediaModel mediaModel = shopMediaRepository.findByMediaUuid(mediaUuid)
                .filter(ShopMediaModel::isCompleted)
                // 누구나 부르는 주소라 사업자 서류는 없는 파일처럼 응답
                .filter(media -> isPublicImage(media.getPurpose()))
                .orElseThrow(() -> new BusinessException(ShopErrorCode.MEDIA_NOT_FOUND));

        return mediaStorage.createViewUrl(mediaModel.getObjectKey(), viewUrlExpiration);
    }

    // 연결된 파일의 S3 objectKey (업로드 완료된 파일만)
    @Override
    public String getObjectKey(Long mediaId) {
        if (mediaId == null) {
            return null;
        }

        return shopMediaRepository.findByMediaId(mediaId)
                .filter(ShopMediaModel::isCompleted)
                .map(ShopMediaModel::getObjectKey)
                .orElse(null);
    }

    // S3 objectKey로 조회용 임시 URL 발급 (쇼핑몰 서비스 경로인 shop/ 하위만 허용)
    // DB를 쓰지 않는 작업이라 트랜잭션 없이 실행
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String getViewUrlByObjectKey(String objectKey) {
        if (objectKey == null || objectKey.isBlank() || !objectKey.startsWith("shop/")) {
            return null;
        }

        Matcher publicImage = PUBLIC_OBJECT_KEY.matcher(objectKey);

        // 그 밖의 경로(직접 넣은 데이터 등)는 shop_media에 없을 수 있어 임시 URL을 그대로 발급
        return publicImage.matches()
                ? DOWNLOAD_PATH + publicImage.group(1)
                : mediaStorage.createViewUrl(objectKey, viewUrlExpiration);
    }

    private MediaCompleteResponse toCompleteResponse(ShopMediaModel mediaModel) {
        return MediaCompleteResponse.from(mediaModel, viewUrlOf(mediaModel));
    }

    // 로고·배너는 만료되지 않는 리다이렉트 주소, 사업자 서류는 지금처럼 임시 URL
    private String viewUrlOf(ShopMediaModel mediaModel) {
        return isPublicImage(mediaModel.getPurpose())
                ? DOWNLOAD_PATH + mediaModel.getMediaUuid()
                : mediaStorage.createViewUrl(mediaModel.getObjectKey(), viewUrlExpiration);
    }

    private static boolean isPublicImage(MediaPurpose purpose) {
        return purpose == MediaPurpose.SHOP_LOGO || purpose == MediaPurpose.SHOP_BANNER;
    }
}
