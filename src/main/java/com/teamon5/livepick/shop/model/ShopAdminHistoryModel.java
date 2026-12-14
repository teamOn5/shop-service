package com.teamon5.livepick.shop.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopAdminHistoryModel {

    private Long shopAdminHistoryId;
    private Long shopId;
    private String targetUserUuid;
    private String actorUserUuid;
    private ShopAdminActionType actionType;
    private ShopAdminRole previousRole;
    private ShopAdminRole changedRole;
    private String changeReason;
    private LocalDateTime createdAt;

    // 쇼핑몰을 개설 신청해서 오너가 된 이력
    public static ShopAdminHistoryModel created(Long shopId, String userUuid) {
        return ShopAdminHistoryModel.builder()
                .shopId(shopId)
                .targetUserUuid(userUuid)
                .actorUserUuid(userUuid)
                .actionType(ShopAdminActionType.CREATED)
                .changedRole(ShopAdminRole.OWNER)
                .build();
    }

    // 초대코드로 직원 합류한 이력 (본인이 직접 참여)
    public static ShopAdminHistoryModel joined(Long shopId, String userUuid) {
        return ShopAdminHistoryModel.builder()
                .shopId(shopId)
                .targetUserUuid(userUuid)
                .actorUserUuid(userUuid)
                .actionType(ShopAdminActionType.JOINED)
                .changedRole(ShopAdminRole.STAFF)
                .build();
    }

    // 오너가 직원을 삭제한 이력
    public static ShopAdminHistoryModel removed(Long shopId, String targetUserUuid, String ownerUserUuid) {
        return ShopAdminHistoryModel.builder()
                .shopId(shopId)
                .targetUserUuid(targetUserUuid)
                .actorUserUuid(ownerUserUuid)
                .actionType(ShopAdminActionType.REMOVED)
                .previousRole(ShopAdminRole.STAFF)
                .build();
    }
}
