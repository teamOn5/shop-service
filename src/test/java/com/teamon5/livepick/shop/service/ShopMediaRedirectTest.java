
package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.MediaUploadStatus;
import com.teamon5.livepick.shop.model.ShopMediaModel;
import com.teamon5.livepick.shop.repository.ShopMediaRepository;
import com.teamon5.livepick.shop.storage.MediaStorage;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// 로고·배너는 리다이렉트 주소, 사업자 서류는 지금처럼 임시 URL
class ShopMediaRedirectTest {

    private final ShopMediaRepository repository = mock(ShopMediaRepository.class);
    private final MediaStorage storage = mock(MediaStorage.class);
    private final ShopMediaService service = new ShopMediaServiceImpl(repository, storage, 300, 600);

    @Test
    void 로고와_배너는_리다이렉트_주소를_준다() {
        ShopMediaModel logo = completed(MediaPurpose.SHOP_LOGO, "image/png");
        when(repository.findByMediaId(1L)).thenReturn(Optional.of(logo));

        assertThat(service.getViewUrl(1L)).isEqualTo("/api/v1/shop/media/" + logo.getMediaUuid());
        assertThat(service.getViewUrlByObjectKey(logo.getObjectKey()))
                .isEqualTo("/api/v1/shop/media/" + logo.getMediaUuid());
    }

    @Test
    void 리다이렉트_대상은_S3_임시_URL이다() {
        ShopMediaModel banner = completed(MediaPurpose.SHOP_BANNER, "image/jpeg");
        when(repository.findByMediaUuid(banner.getMediaUuid())).thenReturn(Optional.of(banner));
        when(storage.createViewUrl(eq(banner.getObjectKey()), any())).thenReturn("https://s3.test/banner");

        assertThat(service.getDownloadUrl(banner.getMediaUuid())).isEqualTo("https://s3.test/banner");
    }

    @Test
    void 사업자_서류는_공개_주소로_받을_수_없다() {
        ShopMediaModel document = completed(MediaPurpose.BUSINESS_CERTIFICATE, "application/pdf");
        when(repository.findByMediaUuid(document.getMediaUuid())).thenReturn(Optional.of(document));

        assertThatThrownBy(() -> service.getDownloadUrl(document.getMediaUuid()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void 직접_넣은_objectKey는_임시_URL을_그대로_준다() {
        when(storage.createViewUrl(eq("shop/dummy.webp"), any())).thenReturn("https://s3.test/dummy");

        assertThat(service.getViewUrlByObjectKey("shop/dummy.webp")).isEqualTo("https://s3.test/dummy");
    }

    // DB에 직접 넣은 행은 media_type이 업로드 용도 이름과 다를 수 있음 (목록 전체가 500이 되면 안 됨)
    @Test
    void 용도를_알_수_없는_파일은_임시_URL을_준다() {
        ShopMediaModel seeded = ShopMediaModel.builder()
                .mediaId(2L)
                .mediaUuid("seed")
                .mediaType("IMAGE")
                .filePath("shop/seed.png")
                .uploadStatus(MediaUploadStatus.COMPLETED)
                .build();
        when(repository.findByMediaId(2L)).thenReturn(Optional.of(seeded));
        when(repository.findByMediaUuid("seed")).thenReturn(Optional.of(seeded));
        when(storage.createViewUrl(eq("shop/seed.png"), any())).thenReturn("https://s3.test/seed");

        assertThat(service.getViewUrl(2L)).isEqualTo("https://s3.test/seed");
        assertThatThrownBy(() -> service.getDownloadUrl("seed"))
                .isInstanceOf(BusinessException.class);
    }

    private static ShopMediaModel completed(MediaPurpose purpose, String contentType) {
        ShopMediaModel media = ShopMediaModel.issue(
                purpose, "a", contentType, 10, "user", LocalDateTime.now().plusMinutes(5));
        media.complete(10, contentType);
        return media;
    }
}
