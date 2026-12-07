package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopInvitationModel;
import com.teamon5.livepick.shop.model.ShopInvitationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// 쇼핑몰 직원 초대코드 (쇼핑몰마다 공용 코드 하나)
@Entity
@Table(
        name = "shop_invitation",
        uniqueConstraints = @UniqueConstraint(name = "uk_shop_invitation_invite_code", columnNames = "invite_code"),
        indexes = @Index(name = "idx_shop_invitation_shop_id", columnList = "shop_id")
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invitation_id", nullable = false)
    private Long invitationId;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "invitation_uuid", nullable = false, length = 36)
    private String invitationUuid;

    @Column(name = "invite_code", nullable = false, length = 100)
    private String inviteCode;

    @Column(name = "invited_user_uuid", length = 36)
    private String invitedUserUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status", nullable = false, length = 30)
    private ShopInvitationStatus invitationStatus;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private ShopInvitation(
            Long invitationId,
            Long shopId,
            String invitationUuid,
            String inviteCode,
            String invitedUserUuid,
            ShopInvitationStatus invitationStatus,
            LocalDateTime expiresAt,
            LocalDateTime createdAt
    ) {
        this.invitationId = invitationId;
        this.shopId = shopId;
        this.invitationUuid = invitationUuid;
        this.inviteCode = inviteCode;
        this.invitedUserUuid = invitedUserUuid;
        this.invitationStatus = invitationStatus;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    // Model을 Entity로 변환
    public static ShopInvitation from(ShopInvitationModel invitationModel) {
        return ShopInvitation.builder()
                .invitationId(invitationModel.getInvitationId())
                .shopId(invitationModel.getShopId())
                .invitationUuid(invitationModel.getInvitationUuid())
                .inviteCode(invitationModel.getInviteCode())
                .invitedUserUuid(invitationModel.getInvitedUserUuid())
                .invitationStatus(invitationModel.getInvitationStatus())
                .expiresAt(invitationModel.getExpiresAt())
                .createdAt(invitationModel.getCreatedAt())
                .build();
    }

    // Entity를 Model로 변환
    public ShopInvitationModel toModel() {
        return ShopInvitationModel.builder()
                .invitationId(invitationId)
                .shopId(shopId)
                .invitationUuid(invitationUuid)
                .inviteCode(inviteCode)
                .invitedUserUuid(invitedUserUuid)
                .invitationStatus(invitationStatus)
                .expiresAt(expiresAt)
                .createdAt(createdAt)
                .build();
    }
}
