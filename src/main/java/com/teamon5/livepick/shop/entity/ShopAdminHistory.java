package com.teamon5.livepick.shop.entity;

import com.teamon5.livepick.shop.model.ShopAdminActionType;
import com.teamon5.livepick.shop.model.ShopAdminHistoryModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// 쇼핑몰 관리자 변경 이력 (직원 합류, 삭제)
@Entity
@Table(name = "shop_admin_history")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopAdminHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shop_admin_history_id", nullable = false)
    private Long shopAdminHistoryId;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "target_user_uuid", nullable = false, length = 36)
    private String targetUserUuid;

    @Column(name = "actor_user_uuid", length = 36)
    private String actorUserUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private ShopAdminActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_role", length = 30)
    private ShopAdminRole previousRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "changed_role", length = 30)
    private ShopAdminRole changedRole;

    @Column(name = "change_reason", length = 500)
    private String changeReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private ShopAdminHistory(
            Long shopAdminHistoryId,
            Long shopId,
            String targetUserUuid,
            String actorUserUuid,
            ShopAdminActionType actionType,
            ShopAdminRole previousRole,
            ShopAdminRole changedRole,
            String changeReason,
            LocalDateTime createdAt
    ) {
        this.shopAdminHistoryId = shopAdminHistoryId;
        this.shopId = shopId;
        this.targetUserUuid = targetUserUuid;
        this.actorUserUuid = actorUserUuid;
        this.actionType = actionType;
        this.previousRole = previousRole;
        this.changedRole = changedRole;
        this.changeReason = changeReason;
        this.createdAt = createdAt;
    }

    // Model을 Entity로 변환
    public static ShopAdminHistory from(ShopAdminHistoryModel historyModel) {
        return ShopAdminHistory.builder()
                .shopAdminHistoryId(historyModel.getShopAdminHistoryId())
                .shopId(historyModel.getShopId())
                .targetUserUuid(historyModel.getTargetUserUuid())
                .actorUserUuid(historyModel.getActorUserUuid())
                .actionType(historyModel.getActionType())
                .previousRole(historyModel.getPreviousRole())
                .changedRole(historyModel.getChangedRole())
                .changeReason(historyModel.getChangeReason())
                .createdAt(historyModel.getCreatedAt())
                .build();
    }

    // Entity를 Model로 변환
    public ShopAdminHistoryModel toModel() {
        return ShopAdminHistoryModel.builder()
                .shopAdminHistoryId(shopAdminHistoryId)
                .shopId(shopId)
                .targetUserUuid(targetUserUuid)
                .actorUserUuid(actorUserUuid)
                .actionType(actionType)
                .previousRole(previousRole)
                .changedRole(changedRole)
                .changeReason(changeReason)
                .createdAt(createdAt)
                .build();
    }
}
