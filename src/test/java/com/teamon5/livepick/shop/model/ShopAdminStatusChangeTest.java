package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 관리자 심사 승인·정지와 사업자 인증 결과 반영 규칙
class ShopAdminStatusChangeTest {

    @ParameterizedTest
    @EnumSource(value = ShopStatus.class, names = {"PENDING", "SUSPENDED"})
    void 승인_대기나_정지_상태는_승인할_수_있다(ShopStatus current) {
        ShopModel shop = shop(current);

        shop.changeStatusByAdmin(ShopStatus.ACTIVE);

        assertThat(shop.getShopStatus()).isEqualTo(ShopStatus.ACTIVE);
    }

    @Test
    void 휴업_중인_쇼핑몰은_관리자가_영업으로_바꿀_수_없다() {
        ShopModel shop = shop(ShopStatus.INACTIVE);

        assertThatThrownBy(() -> shop.changeStatusByAdmin(ShopStatus.ACTIVE))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.SHOP_APPROVAL_NOT_ALLOWED);
    }

    @ParameterizedTest
    @EnumSource(ShopStatus.class)
    void 정지는_어떤_상태에서도_가능하다(ShopStatus current) {
        ShopModel shop = shop(current);

        shop.changeStatusByAdmin(ShopStatus.SUSPENDED);

        assertThat(shop.getShopStatus()).isEqualTo(ShopStatus.SUSPENDED);
    }

    @ParameterizedTest
    @EnumSource(value = ShopStatus.class, names = {"PENDING", "INACTIVE"})
    void 관리자는_승인과_정지로만_변경한다(ShopStatus target) {
        ShopModel shop = shop(ShopStatus.ACTIVE);

        assertThatThrownBy(() -> shop.changeStatusByAdmin(target))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.INVALID_ADMIN_SHOP_STATUS);
    }

    @Test
    void 인증_요청_상태를_승인하면_인증_일시가_기록된다() {
        ShopBusinessInfoModel info = businessInfo(VerificationStatus.PENDING);

        info.applyVerificationResult(VerificationStatus.VERIFIED, "무시되는 사유");

        assertThat(info.getVerificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
        assertThat(info.getVerifiedAt()).isNotNull();
        assertThat(info.getRejectionReason()).isNull();
    }

    @Test
    void 반려는_사유가_필수다() {
        ShopBusinessInfoModel info = businessInfo(VerificationStatus.PENDING);

        assertThatThrownBy(() -> info.applyVerificationResult(VerificationStatus.REJECTED, " "))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.REJECTION_REASON_REQUIRED);
    }

    @Test
    void 반려하면_사유와_반려_일시가_기록된다() {
        ShopBusinessInfoModel info = businessInfo(VerificationStatus.PENDING);

        info.applyVerificationResult(VerificationStatus.REJECTED, " 서류 식별 불가 ");

        assertThat(info.getVerificationStatus()).isEqualTo(VerificationStatus.REJECTED);
        assertThat(info.getRejectedAt()).isNotNull();
        assertThat(info.getRejectionReason()).isEqualTo("서류 식별 불가");
    }

    @Test
    void 이미_승인된_정보를_반려할_수_없다() {
        ShopBusinessInfoModel info = businessInfo(VerificationStatus.VERIFIED);

        assertThatThrownBy(() -> info.applyVerificationResult(VerificationStatus.REJECTED, "사유"))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ShopErrorCode.VERIFICATION_NOT_REQUESTED);
    }

    @Test
    void 같은_결과를_다시_보내면_그대로_둔다() {
        ShopBusinessInfoModel info = businessInfo(VerificationStatus.VERIFIED);

        info.applyVerificationResult(VerificationStatus.VERIFIED, null);

        assertThat(info.getVerificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
    }

    private static ShopModel shop(ShopStatus status) {
        return ShopModel.builder().shopId(1L).shopUuid("shop-uuid-1").shopName("모노").shopStatus(status).build();
    }

    private static ShopBusinessInfoModel businessInfo(VerificationStatus status) {
        return ShopBusinessInfoModel.builder().shopId(1L).verificationStatus(status).build();
    }
}
