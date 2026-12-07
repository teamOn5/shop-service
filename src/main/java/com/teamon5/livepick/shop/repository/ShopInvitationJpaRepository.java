package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopInvitation;
import com.teamon5.livepick.shop.model.ShopInvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopInvitationJpaRepository extends JpaRepository<ShopInvitation, Long> {

    Optional<ShopInvitation> findFirstByInviteCodeAndInvitationStatusOrderByInvitationIdDesc(
            String inviteCode,
            ShopInvitationStatus invitationStatus
    );

    Optional<ShopInvitation> findFirstByShopIdAndInvitationStatusOrderByInvitationIdDesc(
            Long shopId,
            ShopInvitationStatus invitationStatus
    );

    List<ShopInvitation> findAllByShopIdAndInvitationStatus(Long shopId, ShopInvitationStatus invitationStatus);

    boolean existsByInviteCode(String inviteCode);
}
