
package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopSubscriptionModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "shop_subscription",
        indexes = @Index(
                name = "idx_shop_subscription_subscriber_uuid",
                columnList = "subscriber_uuid"
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id", nullable = false)
    private Long subscriptionId;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "subscriber_uuid", nullable = false, length = 36)
    private String subscriberUuid;

    @Column(name = "subscribed_at", nullable = false)
    private LocalDateTime subscribedAt;

    @Column(name = "unsubscribed_at")
    private LocalDateTime unsubscribedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Builder
    private ShopSubscription(
            Long subscriptionId,
            Long shopId,
            String subscriberUuid,
            LocalDateTime subscribedAt,
            LocalDateTime unsubscribedAt,
            Boolean isActive
    ) {
        this.subscriptionId = subscriptionId;
        this.shopId = shopId;
        this.subscriberUuid = subscriberUuid;
        this.subscribedAt = subscribedAt;
        this.unsubscribedAt = unsubscribedAt;
        this.isActive = isActive;
    }

    public static ShopSubscription from(ShopSubscriptionModel subscriptionModel) {
        return ShopSubscription.builder()
                .subscriptionId(subscriptionModel.getSubscriptionId())
                .shopId(subscriptionModel.getShopId())
                .subscriberUuid(subscriptionModel.getSubscriberUuid())
                .subscribedAt(subscriptionModel.getSubscribedAt())
                .unsubscribedAt(subscriptionModel.getUnsubscribedAt())
                .isActive(subscriptionModel.getIsActive())
                .build();
    }

    public ShopSubscriptionModel toModel() {
        return ShopSubscriptionModel.builder()
                .subscriptionId(subscriptionId)
                .shopId(shopId)
                .subscriberUuid(subscriberUuid)
                .subscribedAt(subscribedAt)
                .unsubscribedAt(unsubscribedAt)
                .isActive(isActive)
                .build();
    }

    @PrePersist
    protected void onCreate() {
        if (subscribedAt == null) {
            subscribedAt = LocalDateTime.now();
        }

        if (isActive == null) {
            isActive = true;
        }
    }
}
