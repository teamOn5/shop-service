package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.ShopCreateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCreateResponse;
import com.teamon5.livepick.shop.dto.response.ShopUrlAvailabilityResponse;
import com.teamon5.livepick.shop.event.ShopEventFactory;
import com.teamon5.livepick.shop.event.ShopEventPublisher;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopAdminHistoryModel;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.ShopMemberPolicy;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopAdminHistoryRepository;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopBusinessInfoRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 쇼핑몰 개설 신청
// 쇼핑몰(승인 대기) + 오너 + 사업자 정보 + 초대코드 + 이력을 한 트랜잭션에서 저장
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCreationServiceImpl implements ShopCreationService {

    private final ShopRepository shopRepository;
    private final ShopAdminRepository shopAdminRepository;
    private final ShopAdminHistoryRepository shopAdminHistoryRepository;
    private final ShopBusinessInfoRepository shopBusinessInfoRepository;
    private final ShopInvitationService shopInvitationService;
    private final ShopMediaService shopMediaService;
    private final ShopEventPublisher shopEventPublisher;
    private final ShopEventFactory shopEventFactory;

    @Override
    @Transactional
    public ShopCreateResponse createShop(String userUuid, ShopCreateRequest request) {
        try {
            return create(userUuid, request);
        } catch (DataIntegrityViolationException exception) {
            // 코드 확인을 동시에 통과한 요청은 DB UNIQUE에서 막힘 → 같은 안내 메시지로 응답
            if (UniqueKeyViolation.matches(exception, UniqueKeyViolation.SHOP_URL)) {
                throw new BusinessException(ShopErrorCode.DUPLICATE_SHOP_URL);
            }

            if (UniqueKeyViolation.matches(exception, UniqueKeyViolation.BUSINESS_NUMBER)) {
                throw new BusinessException(ShopErrorCode.DUPLICATE_BUSINESS_NUMBER);
            }

            throw exception;
        }
    }

    private ShopCreateResponse create(String userUuid, ShopCreateRequest request) {
        // 같은 사용자가 동시에 여러 번 신청해도 오너 3개 제한을 넘지 않도록 사용자의 관리자 행을 먼저 잠금
        shopAdminRepository.lockByUserUuid(userUuid);

        long ownedShopCount = shopAdminRepository.findAllActiveByUserUuid(userUuid).stream()
                .filter(ShopAdminModel::isOwner)
                .count();

        if (ownedShopCount >= ShopMemberPolicy.MAX_OWNED_SHOPS) {
            throw new BusinessException(ShopErrorCode.OWNED_SHOP_LIMIT_EXCEEDED);
        }

        if (shopRepository.existsByShopUrlForUpdate(request.shopUrl())) {
            throw new BusinessException(ShopErrorCode.DUPLICATE_SHOP_URL);
        }

        if (shopBusinessInfoRepository.existsByBusinessNumberAndShopIdNotForUpdate(request.businessNumber(), null)) {
            throw new BusinessException(ShopErrorCode.DUPLICATE_BUSINESS_NUMBER);
        }

        ShopModel savedShop = shopRepository.save(ShopModel.create(
                request.shopName(),
                request.shopDescription(),
                request.shopUrl(),
                request.customerServicePhone(),
                request.customerServiceEmail(),
                request.shopAddress(),
                resolveMediaId(request.logoMediaId(), userUuid, MediaPurpose.SHOP_LOGO),
                resolveMediaId(request.bannerMediaId(), userUuid, MediaPurpose.SHOP_BANNER)
        ));
        Long shopId = savedShop.getShopId();

        shopAdminRepository.save(ShopAdminModel.createOwner(shopId, userUuid));
        shopAdminHistoryRepository.save(ShopAdminHistoryModel.created(shopId, userUuid));
        shopBusinessInfoRepository.save(ShopBusinessInfoModel.create(
                shopId,
                request.businessNumber(),
                request.businessName(),
                request.representativeName(),
                request.businessAddress(),
                request.ecommerceLicenseNumber(),
                resolveMediaId(request.businessCertificateMediaId(), userUuid, MediaPurpose.BUSINESS_CERTIFICATE),
                resolveMediaId(request.salesLicenseMediaId(), userUuid, MediaPurpose.SALES_LICENSE)
        ));

        // 개설 신청 이벤트 (관리자 승인 대기 목록, 검색, Read DB에서 사용)
        shopEventPublisher.publish(shopEventFactory.created(savedShop, userUuid));

        // 초대코드는 처음 조회할 때 발급되므로 여기서 바로 발급해서 응답에 담음
        String invitationCode = shopInvitationService.getInvitationCode(savedShop.getShopUuid()).invitationCode();

        return ShopCreateResponse.of(savedShop, invitationCode);
    }

    // 쇼핑몰 URL 사용 가능 여부 (형식이 틀려도 사용 불가로 응답)
    @Override
    public ShopUrlAvailabilityResponse checkShopUrl(String shopUrl) {
        boolean available = shopUrl != null
                && shopUrl.matches(ShopCreateRequest.SHOP_URL_PATTERN)
                && !shopRepository.existsByShopUrl(shopUrl);

        return new ShopUrlAvailabilityResponse(shopUrl, available);
    }

    // 파일 ID가 비어 있으면 첨부하지 않음, 있으면 본인이 올린 같은 용도의 업로드 완료 파일인지 확인
    private Long resolveMediaId(String mediaUuid, String userUuid, MediaPurpose purpose) {
        if (mediaUuid == null || mediaUuid.isBlank()) {
            return null;
        }

        return shopMediaService.getAttachableMediaId(mediaUuid, userUuid, purpose);
    }
}
