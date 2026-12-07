package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.InvitationAcceptResponse;
import com.teamon5.livepick.shop.dto.response.InvitationCodeResponse;
import com.teamon5.livepick.shop.model.ShopAdminHistoryModel;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopInvitationModel;
import com.teamon5.livepick.shop.model.ShopMemberPolicy;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopAdminHistoryRepository;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopInvitationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

// 쇼핑몰 직원 초대코드 (쇼핑몰마다 공용 코드 하나, 만료 없음)
@Service
@Transactional(readOnly = true)
public class ShopInvitationServiceImpl implements ShopInvitationService {

    private static final String INVALID_CODE_MESSAGE = "유효하지 않은 초대코드입니다.";
    private static final int MAX_CODE_GENERATION_ATTEMPTS = 5;

    private final ShopFinder shopFinder;
    private final ShopAdminRepository shopAdminRepository;
    private final ShopInvitationRepository shopInvitationRepository;
    private final ShopAdminHistoryRepository shopAdminHistoryRepository;
    private final TransactionTemplate transactionTemplate;

    public ShopInvitationServiceImpl(
            ShopFinder shopFinder,
            ShopAdminRepository shopAdminRepository,
            ShopInvitationRepository shopInvitationRepository,
            ShopAdminHistoryRepository shopAdminHistoryRepository,
            PlatformTransactionManager transactionManager
    ) {
        this.shopFinder = shopFinder;
        this.shopAdminRepository = shopAdminRepository;
        this.shopInvitationRepository = shopInvitationRepository;
        this.shopAdminHistoryRepository = shopAdminHistoryRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    // 초대코드 조회
    // 이 기능 전에 만들어진 쇼핑몰은 코드가 없으므로 처음 조회할 때 발급
    // 동시에 조회해도 코드가 두 개 생기지 않도록 쇼핑몰 행을 먼저 잠금
    @Override
    @Transactional
    public InvitationCodeResponse getInvitationCode(String shopUuid) {
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        ShopInvitationModel invitationModel = shopInvitationRepository.findActiveByShopId(shopModel.getShopId())
                .orElseGet(() -> issueNewCode(shopModel.getShopId()));

        return InvitationCodeResponse.from(invitationModel);
    }

    // 초대코드 재설정
    // 이미 참여한 직원은 그대로 두고, 기존 코드로는 더 이상 참여할 수 없음
    @Override
    @Transactional
    public InvitationCodeResponse resetInvitationCode(String shopUuid) {
        // 재설정과 참여가 동시에 들어와도 순서대로 처리되도록 쇼핑몰 행을 잠금
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        if (shopModel.isSuspended()) {
            throw new IllegalStateException("운영 정지된 쇼핑몰은 초대코드를 재설정할 수 없습니다.");
        }

        List<ShopInvitationModel> activeInvitations = shopInvitationRepository.findAllActiveByShopId(shopModel.getShopId());

        for (ShopInvitationModel activeInvitation : activeInvitations) {
            activeInvitation.revoke();
            shopInvitationRepository.save(activeInvitation);
        }

        return InvitationCodeResponse.from(issueNewCode(shopModel.getShopId()));
    }

    // 초대코드로 직원 참여
    // 1. 코드로 쇼핑몰을 찾고 (트랜잭션 밖)
    // 2. 새 트랜잭션에서 사용자 → 쇼핑몰 순서로 잠근 뒤 코드·인원 제한을 다시 확인하고 저장
    // 잠그기 전에 읽은 값으로 인원을 세면 MySQL에서 동시에 들어온 다른 참여를 못 볼 수 있어서,
    // 잠금을 트랜잭션의 첫 작업으로 두고 확인은 모두 잠근 뒤에 함
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public InvitationAcceptResponse acceptInvitation(String invitationCode, String userUuid) {
        String normalizedCode = ShopInvitationModel.normalizeCode(invitationCode);

        // 코드 조회도 짧은 트랜잭션으로 따로 실행해서 DB 연결을 바로 돌려줌
        // (트랜잭션 밖에서 조회하면 참여 처리가 끝날 때까지 연결을 하나 더 붙잡고 있어서, 요청이 몰리면 연결이 모자람)
        Long shopId = transactionTemplate.execute(status -> shopInvitationRepository.findActiveByInviteCode(normalizedCode)
                .map(ShopInvitationModel::getShopId)
                .orElseThrow(() -> new IllegalArgumentException(INVALID_CODE_MESSAGE)));

        return transactionTemplate.execute(status -> joinShop(shopId, normalizedCode, userUuid));
    }

    private InvitationAcceptResponse joinShop(Long shopId, String inviteCode, String userUuid) {
        // 같은 사용자가 여러 쇼핑몰에 동시에 참여해도 직원 3개 제한을 넘지 않도록 사용자 행을 잠금
        shopAdminRepository.lockByUserUuid(userUuid);
        // 같은 쇼핑몰에 여러 명이 동시에 참여해도 5명 제한을 넘지 않도록 쇼핑몰 행을 잠금
        ShopModel shopModel = shopFinder.getShopForUpdate(shopId);

        // 잠그는 동안 오너가 코드를 재설정했을 수 있으므로 다시 확인
        shopInvitationRepository.findActiveByInviteCode(inviteCode)
                .filter(invitation -> invitation.getShopId().equals(shopId))
                .orElseThrow(() -> new IllegalArgumentException(INVALID_CODE_MESSAGE));

        if (shopModel.isSuspended()) {
            throw new IllegalStateException("운영 정지된 쇼핑몰에는 참여할 수 없습니다.");
        }

        List<ShopAdminModel> myAdmins = shopAdminRepository.findAllActiveByUserUuid(userUuid);

        if (myAdmins.stream().anyMatch(admin -> admin.getShopId().equals(shopId))) {
            throw new IllegalStateException("이미 참여 중인 쇼핑몰입니다.");
        }

        long myStaffShopCount = myAdmins.stream().filter(ShopAdminModel::isStaff).count();

        if (myStaffShopCount >= ShopMemberPolicy.MAX_STAFF_SHOPS) {
            throw new IllegalStateException(
                    "직원으로 참여할 수 있는 쇼핑몰은 최대 " + ShopMemberPolicy.MAX_STAFF_SHOPS + "개입니다.");
        }

        long memberCount = shopAdminRepository.countActiveByShopId(shopId);

        if (memberCount >= ShopMemberPolicy.MAX_MEMBERS_PER_SHOP) {
            throw new IllegalStateException(
                    "쇼핑몰 구성원이 가득 찼습니다. (최대 " + ShopMemberPolicy.MAX_MEMBERS_PER_SHOP + "명)");
        }

        shopAdminRepository.save(ShopAdminModel.joinAsStaff(shopId, userUuid));
        shopAdminHistoryRepository.save(ShopAdminHistoryModel.joined(shopId, userUuid));

        return new InvitationAcceptResponse(shopModel.getShopUuid(), shopModel.getShopName());
    }

    // 다른 쇼핑몰(예전 코드 포함)과 겹치지 않는 새 코드 발급
    private ShopInvitationModel issueNewCode(Long shopId) {
        for (int attempt = 0; attempt < MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            String inviteCode = ShopInvitationModel.generateCode();

            if (!shopInvitationRepository.existsByInviteCode(inviteCode)) {
                try {
                    return shopInvitationRepository.save(ShopInvitationModel.issue(shopId, inviteCode));
                } catch (DataIntegrityViolationException exception) {
                    // 다른 쇼핑몰이 같은 순간 같은 코드를 발급한 경우 (DB UNIQUE)
                    if (UniqueKeyViolation.matches(exception, UniqueKeyViolation.INVITE_CODE)) {
                        throw new IllegalStateException("초대코드 발급에 실패했습니다. 다시 시도해 주세요.");
                    }

                    throw exception;
                }
            }
        }

        throw new IllegalStateException("초대코드 발급에 실패했습니다. 잠시 후 다시 시도해 주세요.");
    }
}
