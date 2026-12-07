package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopInvitationModel;

import java.util.List;
import java.util.Optional;

public interface ShopInvitationRepository {

    // 사용 중인(ACTIVE) 초대코드로 조회
    Optional<ShopInvitationModel> findActiveByInviteCode(String inviteCode);

    // 쇼핑몰의 사용 중인 초대코드 조회
    Optional<ShopInvitationModel> findActiveByShopId(Long shopId);

    // 쇼핑몰의 사용 중인 초대코드 전체 (재설정할 때 모두 사용 중지)
    List<ShopInvitationModel> findAllActiveByShopId(Long shopId);

    // 예전에 쓰던 코드까지 포함해서 같은 코드가 있는지
    boolean existsByInviteCode(String inviteCode);

    ShopInvitationModel save(ShopInvitationModel invitationModel);
}
