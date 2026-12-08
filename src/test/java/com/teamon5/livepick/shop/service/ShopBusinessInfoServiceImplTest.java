package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.model.VerificationStatus;
import com.teamon5.livepick.shop.repository.ShopBusinessInfoRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.lang.reflect.RecordComponent;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 사용자 화면용 사업자 정보 조회
class ShopBusinessInfoServiceImplTest {

    private static final String SHOP_UUID = "shop-uuid-1";
    private static final Long SHOP_ID = 1L;
    private static final LocalDateTime VERIFIED_AT = LocalDateTime.of(2026, 11, 1, 10, 0);

    private ShopRepository shopRepository;
    private ShopBusinessInfoRepository shopBusinessInfoRepository;
    private ShopMediaService shopMediaService;
    private ShopBusinessInfoServiceImpl shopBusinessInfoService;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        shopBusinessInfoRepository = mock(ShopBusinessInfoRepository.class);
        shopMediaService = mock(ShopMediaService.class);

        shopBusinessInfoService = new ShopBusinessInfoServiceImpl(
                new ShopFinder(shopRepository),
                shopBusinessInfoRepository,
                shopMediaService
        );
    }

    @Test
    void 인증_완료된_사업자_정보는_공개_항목만_반환한다() {
        givenShop(ShopStatus.ACTIVE, null);
        givenBusinessInfo(VerificationStatus.VERIFIED);

        ShopPublicBusinessInfoResponse response = shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID);

        assertThat(response).isNotNull();
        assertThat(response.shopUuid()).isEqualTo(SHOP_UUID);
        assertThat(response.businessNumber()).isEqualTo("123-45-67890");
        assertThat(response.businessName()).isEqualTo("모노아카이브");
        assertThat(response.representativeName()).isEqualTo("김모노");
        assertThat(response.businessAddress()).isEqualTo("서울시 성동구 연무장길 1");
        assertThat(response.ecommerceLicenseNumber()).isEqualTo("2026-서울성동-0001");
        assertThat(response.verificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
        assertThat(response.verifiedAt()).isEqualTo(VERIFIED_AT);

        // 서류 파일은 공개하지 않으므로 조회용 URL도 발급하지 않음
        verify(shopMediaService, never()).getViewUrl(any());
    }

    @Test
    void 휴업_중인_쇼핑몰도_인증_완료된_사업자_정보를_반환한다() {
        givenShop(ShopStatus.INACTIVE, null);
        givenBusinessInfo(VerificationStatus.VERIFIED);

        assertThat(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID)).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = VerificationStatus.class, names = {"PENDING", "REJECTED"})
    void 인증_대기나_반려된_사업자_정보는_null을_반환한다(VerificationStatus verificationStatus) {
        givenShop(ShopStatus.ACTIVE, null);
        givenBusinessInfo(verificationStatus);

        assertThat(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID)).isNull();
    }

    @Test
    void 사업자_정보가_등록되지_않았으면_null을_반환한다() {
        givenShop(ShopStatus.ACTIVE, null);
        when(shopBusinessInfoRepository.findByShopId(SHOP_ID)).thenReturn(Optional.empty());

        assertThat(shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID)).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = ShopStatus.class, names = {"PENDING", "SUSPENDED"})
    void 사용자에게_공개되지_않는_쇼핑몰은_없는_쇼핑몰로_처리한다(ShopStatus shopStatus) {
        givenShop(shopStatus, null);
        givenBusinessInfo(VerificationStatus.VERIFIED);

        assertShopNotFound();
    }

    @Test
    void 삭제된_쇼핑몰은_없는_쇼핑몰로_처리한다() {
        givenShop(ShopStatus.ACTIVE, LocalDateTime.of(2026, 12, 1, 0, 0));
        givenBusinessInfo(VerificationStatus.VERIFIED);

        assertShopNotFound();
    }

    @Test
    void 존재하지_않는_쇼핑몰은_없는_쇼핑몰로_처리한다() {
        when(shopRepository.findByShopUuid(SHOP_UUID)).thenReturn(Optional.empty());

        assertShopNotFound();
    }

    @Test
    void 공개용_응답에는_서류_파일과_반려_정보가_없다() {
        List<String> fieldNames = Arrays.stream(ShopPublicBusinessInfoResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(fieldNames).doesNotContain(
                "businessCertificateUrl",
                "salesLicenseUrl",
                "rejectionReason",
                "rejectedAt"
        );
    }

    @Test
    void 판매자용_사업자_정보_조회는_인증_상태와_상관없이_기존대로_반환한다() {
        givenShop(ShopStatus.PENDING, null);
        givenBusinessInfo(VerificationStatus.REJECTED);

        assertThat(shopBusinessInfoService.getBusinessInfo(SHOP_UUID).rejectionReason()).isEqualTo("서류 확인 불가");
    }

    private void assertShopNotFound() {
        assertThatThrownBy(() -> shopBusinessInfoService.getPublicBusinessInfo(SHOP_UUID))
                .isInstanceOf(BusinessException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(ShopErrorCode.SHOP_NOT_FOUND);
    }

    private void givenShop(ShopStatus shopStatus, LocalDateTime deletedAt) {
        ShopModel shopModel = ShopModel.builder()
                .shopId(SHOP_ID)
                .shopUuid(SHOP_UUID)
                .shopName("MONO ARCHIVE")
                .shopUrl("mono-archive")
                .shopStatus(shopStatus)
                .deletedAt(deletedAt)
                .build();

        when(shopRepository.findByShopUuid(SHOP_UUID)).thenReturn(Optional.of(shopModel));
    }

    private void givenBusinessInfo(VerificationStatus verificationStatus) {
        boolean isVerified = verificationStatus == VerificationStatus.VERIFIED;
        boolean isRejected = verificationStatus == VerificationStatus.REJECTED;

        ShopBusinessInfoModel businessInfoModel = ShopBusinessInfoModel.builder()
                .shopId(SHOP_ID)
                .businessNumber("123-45-67890")
                .businessName("모노아카이브")
                .representativeName("김모노")
                .businessAddress("서울시 성동구 연무장길 1")
                .ecommerceLicenseNumber("2026-서울성동-0001")
                .businessCertificateMediaId(10L)
                .salesLicenseMediaId(11L)
                .verificationStatus(verificationStatus)
                .verifiedAt(isVerified ? VERIFIED_AT : null)
                .rejectedAt(isRejected ? LocalDateTime.of(2026, 11, 2, 10, 0) : null)
                .rejectionReason(isRejected ? "서류 확인 불가" : null)
                .build();

        when(shopBusinessInfoRepository.findByShopId(SHOP_ID)).thenReturn(Optional.of(businessInfoModel));
    }
}
