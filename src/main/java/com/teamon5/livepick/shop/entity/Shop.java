
package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "shop",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_shop_shop_url",
                        columnNames = "shop_url"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "shop_uuid", nullable = false, length = 36)
    private String shopUuid;

    @Column(name = "shop_name", nullable = false, length = 100)
    private String shopName;

    @Column(name = "shop_description", columnDefinition = "TEXT")
    private String shopDescription;

    @Column(name = "shop_url", length = 255)
    private String shopUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "shop_status", nullable = false, length = 30)
    private ShopStatus shopStatus;

    @Column(name = "customer_service_phone", length = 30)
    private String customerServicePhone;

    @Column(name = "customer_service_email", length = 255)
    private String customerServiceEmail;

    @Column(name = "shop_address", length = 500)
    private String shopAddress;

    @Column(name = "logo_media_id")
    private Long logoMediaId;

    @Column(name = "banner_media_id")
    private Long bannerMediaId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder
    private Shop(
            Long shopId,
            String shopUuid,
            String shopName,
            String shopDescription,
            String shopUrl,
            ShopStatus shopStatus,
            String customerServicePhone,
            String customerServiceEmail,
            String shopAddress,
            Long logoMediaId,
            Long bannerMediaId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime deletedAt
    ) {
        this.shopId = shopId;
        this.shopUuid = shopUuid;
        this.shopName = shopName;
        this.shopDescription = shopDescription;
        this.shopUrl = shopUrl;
        this.shopStatus = shopStatus;
        this.customerServicePhone = customerServicePhone;
        this.customerServiceEmail = customerServiceEmail;
        this.shopAddress = shopAddress;
        this.logoMediaId = logoMediaId;
        this.bannerMediaId = bannerMediaId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Shop from(ShopModel shopModel) {
        return Shop.builder()
                .shopId(shopModel.getShopId())
                .shopUuid(shopModel.getShopUuid())
                .shopName(shopModel.getShopName())
                .shopDescription(shopModel.getShopDescription())
                .shopUrl(shopModel.getShopUrl())
                .shopStatus(shopModel.getShopStatus())
                .customerServicePhone(shopModel.getCustomerServicePhone())
                .customerServiceEmail(shopModel.getCustomerServiceEmail())
                .shopAddress(shopModel.getShopAddress())
                .logoMediaId(shopModel.getLogoMediaId())
                .bannerMediaId(shopModel.getBannerMediaId())
                .createdAt(shopModel.getCreatedAt())
                .updatedAt(shopModel.getUpdatedAt())
                .deletedAt(shopModel.getDeletedAt())
                .build();
    }

    public ShopModel toModel() {
        return ShopModel.builder()
                .shopId(shopId)
                .shopUuid(shopUuid)
                .shopName(shopName)
                .shopDescription(shopDescription)
                .shopUrl(shopUrl)
                .shopStatus(shopStatus)
                .customerServicePhone(customerServicePhone)
                .customerServiceEmail(customerServiceEmail)
                .shopAddress(shopAddress)
                .logoMediaId(logoMediaId)
                .bannerMediaId(bannerMediaId)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (shopUuid == null) {
            shopUuid = UUID.randomUUID().toString();
        }

        if (shopStatus == null) {
            shopStatus = ShopStatus.PENDING;
        }

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
