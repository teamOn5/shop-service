package com.teamon5.livepick.shop.model;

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

    // 쇼핑몰 기본 정보 수정
    public void updateInfo(String shopName, String shopDescription, String shopUrl, String shopAddress) {
        validateNotDeleted();

        if (shopName == null || shopName.isBlank()) {
            throw new IllegalArgumentException("쇼핑몰 이름은 필수입니다.");
        }

        this.shopName = shopName;
        this.shopDescription = shopDescription;
        this.shopUrl = shopUrl;
        this.shopAddress = shopAddress;
    }

    // 영업 상태 변경 (영업 / 휴업)
    public void changeOperatingStatus(ShopStatus newStatus) {
        validateNotDeleted();

        // 수정: 현재 상태가 영업/휴업일 때만 변경 가능하도록 변경 (상태가 null이어도 거부)
        if (shopStatus != ShopStatus.ACTIVE && shopStatus != ShopStatus.INACTIVE) {
            throw new IllegalStateException("승인 대기 또는 정지 상태에서는 영업 상태를 변경할 수 없습니다.");
        }

        if (newStatus != ShopStatus.ACTIVE && newStatus != ShopStatus.INACTIVE) {
            throw new IllegalArgumentException("영업 상태는 영업(ACTIVE) 또는 휴업(INACTIVE)으로만 변경할 수 있습니다.");
        }

        this.shopStatus = newStatus;
    }

    // 고객센터 정보 수정
    public void updateCustomerService(String customerServicePhone, String customerServiceEmail) {
        validateNotDeleted();

        this.customerServicePhone = customerServicePhone;
        this.customerServiceEmail = customerServiceEmail;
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

    private void validateNotDeleted() {
        if (isDeleted()) {
            throw new IllegalStateException("삭제된 쇼핑몰입니다.");
        }
    }
}
