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
public class ShopModel {

    private Long shopId;
    private String shopUuid;
    private String shopName;
    private String shopDescription;
    private String shopUrl;
    private ShopStatus shopStatus;
    private String customerServicePhone;
    private String customerServiceEmail;
    private String shopAddress;
    private Long logoMediaId;
    private Long bannerMediaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    // 추가: 쇼핑몰 개설 신청 (관리자 승인 전까지 승인 대기 상태)
    public static ShopModel create(
            String shopName,
            String shopDescription,
            String shopUrl,
            String customerServicePhone,
            String customerServiceEmail,
            String shopAddress,
            Long logoMediaId,
            Long bannerMediaId
    ) {
        return ShopModel.builder()
                .shopName(shopName)
                .shopDescription(clearIfEmpty(shopDescription))
                .shopUrl(shopUrl)
                .shopStatus(ShopStatus.PENDING)
                .customerServicePhone(clearIfEmpty(customerServicePhone))
                .customerServiceEmail(clearIfEmpty(customerServiceEmail))
                .shopAddress(clearIfEmpty(shopAddress))
                .logoMediaId(logoMediaId)
                .bannerMediaId(bannerMediaId)
                .build();
    }

    // 쇼핑몰 기본 정보 수정
    // 수정: null이면 기존 값 유지, 빈 문자열("")이면 값을 비움 (이름은 비울 수 없음)
    public void updateInfo(String shopName, String shopDescription, String shopUrl, String shopAddress) {
        validateNotDeleted();

        if (shopName != null && shopName.isBlank()) {
            throw new BusinessException(ShopErrorCode.SHOP_NAME_BLANK);
        }

        this.shopName = keepIfNull(shopName, this.shopName);
        this.shopDescription = clearIfEmpty(keepIfNull(shopDescription, this.shopDescription));
        this.shopUrl = clearIfEmpty(keepIfNull(shopUrl, this.shopUrl));
        this.shopAddress = clearIfEmpty(keepIfNull(shopAddress, this.shopAddress));
    }

    // 영업 상태 변경 (영업 / 휴업)
    public void changeOperatingStatus(ShopStatus newStatus) {
        validateNotDeleted();

        // 수정: 현재 상태가 영업/휴업일 때만 변경 가능하도록 변경 (상태가 null이어도 거부)
        if (shopStatus != ShopStatus.ACTIVE && shopStatus != ShopStatus.INACTIVE) {
            throw new BusinessException(ShopErrorCode.OPERATING_STATUS_NOT_CHANGEABLE);
        }

        if (newStatus != ShopStatus.ACTIVE && newStatus != ShopStatus.INACTIVE) {
            throw new BusinessException(ShopErrorCode.INVALID_OPERATING_STATUS);
        }

        this.shopStatus = newStatus;
    }

    // 고객센터 정보 수정
    // 수정: null이면 기존 값 유지, 빈 문자열("")이면 값을 비움
    public void updateCustomerService(String customerServicePhone, String customerServiceEmail) {
        validateNotDeleted();

        this.customerServicePhone = clearIfEmpty(keepIfNull(customerServicePhone, this.customerServicePhone));
        this.customerServiceEmail = clearIfEmpty(keepIfNull(customerServiceEmail, this.customerServiceEmail));
    }

    // 로고 이미지 변경
    public void changeLogo(Long logoMediaId) {
        validateNotDeleted();

        this.logoMediaId = logoMediaId;
    }

    // 배너 이미지 변경
    public void changeBanner(Long bannerMediaId) {
        validateNotDeleted();

        this.bannerMediaId = bannerMediaId;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    // 사용자 화면에 보여줄 수 있는 쇼핑몰인지 (영업·휴업만 노출, 승인 대기·정지는 숨김)
    public boolean isVisibleToUser() {
        return !isDeleted() && ShopStatus.isVisibleToUser(shopStatus);
    }

    // 구독할 수 있는 쇼핑몰인지 (영업 중일 때만 구독 가능)
    public boolean isSubscribable() {
        return !isDeleted() && shopStatus == ShopStatus.ACTIVE;
    }

    // 추가: 운영 정지된 쇼핑몰인지 (정지된 쇼핑몰은 직원 초대·참여 불가)
    public boolean isSuspended() {
        return shopStatus == ShopStatus.SUSPENDED;
    }

    // 추가: 부분 수정용 - 새 값이 null이면 기존 값 유지
    private static String keepIfNull(String newValue, String currentValue) {
        return newValue == null ? currentValue : newValue;
    }

    // 추가: 부분 수정용 - 빈 문자열이면 값을 비움(null로 저장)
    private static String clearIfEmpty(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private void validateNotDeleted() {
        if (isDeleted()) {
            throw new BusinessException(ShopErrorCode.SHOP_DELETED);
        }
    }
}
