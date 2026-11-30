package com.teamon5.livepick.shop.entity;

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
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop")
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shop {

    // 수정: 쇼핑몰 등록 시 DB가 ID를 자동 증가로 생성하도록 변경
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

    // 수정: 문자열 대신 ShopStatus enum을 사용하고 DB에는 이름(PENDING 등)으로 저장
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

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // 수정: Model에서 Entity로 변환할 때 모든 값을 넣을 수 있도록 Builder 생성자 추가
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

    @PrePersist
    protected void onCreate() {
        if (shopUuid == null) {
            shopUuid = UUID.randomUUID().toString();
        }

        // 수정: 상태 기본값을 enum으로 변경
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
