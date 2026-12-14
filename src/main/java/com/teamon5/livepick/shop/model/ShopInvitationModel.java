package com.teamon5.livepick.shop.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopInvitationModel {

    // 헷갈리기 쉬운 글자(0, O, 1, I, L)를 뺀 대문자·숫자 31개
    private static final String CODE_CHARACTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_GROUP_COUNT = 3;
    private static final int CODE_GROUP_LENGTH = 4;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Long invitationId;
    private Long shopId;
    private String invitationUuid;
    private String inviteCode;
    private String invitedUserUuid;
    private ShopInvitationStatus invitationStatus;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    // 새 공용 초대코드 발급 (만료 없음, 특정 대상 없음)
    public static ShopInvitationModel issue(Long shopId, String inviteCode) {
        return ShopInvitationModel.builder()
                .shopId(shopId)
                .invitationUuid(UUID.randomUUID().toString())
                .inviteCode(inviteCode)
                .invitationStatus(ShopInvitationStatus.ACTIVE)
                .build();
    }

    // 전체 랜덤 초대코드 생성 (예: K7QM-2XPA-9RTD)
    // 쇼핑몰 정보로 만들지 않으므로 쇼핑몰 URL을 알아도 코드를 짐작할 수 없음
    public static String generateCode() {
        StringBuilder code = new StringBuilder();

        for (int group = 0; group < CODE_GROUP_COUNT; group++) {
            if (group > 0) {
                code.append('-');
            }

            for (int i = 0; i < CODE_GROUP_LENGTH; i++) {
                code.append(CODE_CHARACTERS.charAt(RANDOM.nextInt(CODE_CHARACTERS.length())));
            }
        }

        return code.toString();
    }

    // 사용자가 입력한 코드 정리 (앞뒤 공백 제거, 대문자로 통일)
    public static String normalizeCode(String inviteCode) {
        return inviteCode == null ? "" : inviteCode.trim().toUpperCase();
    }

    // 오너가 코드를 재설정하면 기존 코드는 바로 사용할 수 없음
    public void revoke() {
        this.invitationStatus = ShopInvitationStatus.REVOKED;
    }

    public boolean isActive() {
        return invitationStatus == ShopInvitationStatus.ACTIVE;
    }
}
