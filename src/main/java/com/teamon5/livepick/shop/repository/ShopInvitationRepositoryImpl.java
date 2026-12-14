package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopInvitation;
import com.teamon5.livepick.shop.model.ShopInvitationModel;
import com.teamon5.livepick.shop.model.ShopInvitationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopInvitationRepositoryImpl implements ShopInvitationRepository {

    private final ShopInvitationJpaRepository shopInvitationJpaRepository;

    // 사용 중인(ACTIVE) 초대코드로 조회
    @Override
    public Optional<ShopInvitationModel> findActiveByInviteCode(String inviteCode) {
        return shopInvitationJpaRepository
                .findFirstByInviteCodeAndInvitationStatusOrderByInvitationIdDesc(inviteCode, ShopInvitationStatus.ACTIVE)
                .map(ShopInvitation::toModel);
    }

    // 쇼핑몰의 사용 중인 초대코드 조회
    @Override
    public Optional<ShopInvitationModel> findActiveByShopId(Long shopId) {
        return shopInvitationJpaRepository
                .findFirstByShopIdAndInvitationStatusOrderByInvitationIdDesc(shopId, ShopInvitationStatus.ACTIVE)
                .map(ShopInvitation::toModel);
    }

    // 쇼핑몰의 사용 중인 초대코드 전체
    @Override
    public List<ShopInvitationModel> findAllActiveByShopId(Long shopId) {
        return shopInvitationJpaRepository.findAllByShopIdAndInvitationStatus(shopId, ShopInvitationStatus.ACTIVE)
                .stream()
                .map(ShopInvitation::toModel)
                .toList();
    }

    // 같은 코드가 있는지 (사용 중지된 코드 포함)
    @Override
    public boolean existsByInviteCode(String inviteCode) {
        return shopInvitationJpaRepository.existsByInviteCode(inviteCode);
    }

    // 초대코드 저장
    @Override
    public ShopInvitationModel save(ShopInvitationModel invitationModel) {
        return shopInvitationJpaRepository.saveAndFlush(ShopInvitation.from(invitationModel)).toModel();
    }
}
