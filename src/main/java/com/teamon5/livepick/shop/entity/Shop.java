package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop")
// 수정: 등록일과 수정일을 JPA Auditing으로 자동 입력
@EntityListeners(AuditingEntityListener.class)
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

    // 수정: 등록 시 등록일 자동 입력
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정: 등록 및 수정 시 수정일 자동 입력
    @LastModifiedDate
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

    // 수정: Model을 Entity로 변환하는 메서드 추가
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

    // 수정: Entity를 Model로 변환하는 메서드 추가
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

        // 수정: 상태 기본값을 enum으로 변경
        if (shopStatus == null) {
            shopStatus = ShopStatus.PENDING;
        }

        // 수정: 등록일, 수정일은 JPA Auditing이 입력하므로 직접 설정하는 코드와 @PreUpdate 제거
    }
}
