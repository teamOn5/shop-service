package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.event.ShopEventFactory;
import com.teamon5.livepick.shop.event.ShopEventPublisher;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopServiceImpl implements ShopService {

    private final ShopRepository shopRepository;
    private final ShopFinder shopFinder;
    private final ShopMediaService shopMediaService;
    private final ShopEventPublisher shopEventPublisher;
    private final ShopEventFactory shopEventFactory;

    // 쇼핑몰 정보 조회
    @Override
    public ShopResponse getShop(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return toShopResponse(shopModel);
    }

    // 사용자 화면용 쇼핑몰 정보 조회 (승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 처리)
    @Override
    public ShopResponse getShopForUser(String shopUuid) {
        ShopModel shopModel = shopFinder.getVisibleShop(shopUuid);

        return toShopResponse(shopModel);
    }

    // 다른 서비스에 제공하는 쇼핑몰 식별자·운영 상태 조회
    @Override
    public InternalShopResponse getShopForInternal(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return InternalShopResponse.from(shopModel);
    }

    // 쇼핑몰 기본 정보 수정
    // 수정: 로고·배너도 함께 수정 (요청한 사람이 올린, 업로드가 완료된 파일만 연결 가능)
    @Override
    @Transactional
    public ShopResponse updateShop(String shopUuid, String userUuid, ShopUpdateRequest request) {
        // 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        // 이벤트로 알릴 항목(이름, 소개, 로고, 배너)이 바뀌었는지 비교하기 위해 수정 전 값을 보관
        String previousName = shopModel.getShopName();
        String previousDescription = shopModel.getShopDescription();
        Long previousLogoMediaId = shopModel.getLogoMediaId();
        Long previousBannerMediaId = shopModel.getBannerMediaId();

        // 추가: 다른 쇼핑몰이 쓰는 URL로는 바꿀 수 없음
        if (request.shopUrl() != null && !request.shopUrl().isBlank()
                && !request.shopUrl().equals(shopModel.getShopUrl())
                && shopRepository.existsByShopUrl(request.shopUrl())) {
            throw new BusinessException(ShopErrorCode.DUPLICATE_SHOP_URL);
        }

        shopModel.updateInfo(
                request.shopName(),
                request.shopDescription(),
                request.shopUrl(),
                request.shopAddress()
        );

        // null이면 기존 이미지 유지, 빈 문자열이면 이미지 삭제
        if (request.logoMediaId() != null) {
            shopModel.changeLogo(resolveMediaId(request.logoMediaId(), userUuid, MediaPurpose.SHOP_LOGO));
        }

        if (request.bannerMediaId() != null) {
            shopModel.changeBanner(resolveMediaId(request.bannerMediaId(), userUuid, MediaPurpose.SHOP_BANNER));
        }

        try {
            ShopModel savedShop = shopRepository.save(shopModel);

            // URL·주소만 바뀐 경우는 이벤트에 담을 내용이 없으므로 발행하지 않음
            boolean eventFieldsChanged = !Objects.equals(previousName, savedShop.getShopName())
                    || !Objects.equals(previousDescription, savedShop.getShopDescription())
                    || !Objects.equals(previousLogoMediaId, savedShop.getLogoMediaId())
                    || !Objects.equals(previousBannerMediaId, savedShop.getBannerMediaId());

            if (eventFieldsChanged) {
                shopEventPublisher.publish(shopEventFactory.updated(savedShop));
            }

            return toShopResponse(savedShop);
        } catch (DataIntegrityViolationException exception) {
            // 추가: 같은 URL로 동시에 바꾼 경우 DB UNIQUE에서 막힘
            if (UniqueKeyViolation.matches(exception, UniqueKeyViolation.SHOP_URL)) {
                throw new BusinessException(ShopErrorCode.DUPLICATE_SHOP_URL);
            }

            throw exception;
        }
    }

    // 쇼핑몰 영업 상태 변경 (영업 / 휴업)
    @Override
    @Transactional
    public ShopResponse changeOperatingStatus(String shopUuid, ShopOperatingStatusRequest request) {
        // 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        ShopStatus previousStatus = shopModel.getShopStatus();

        shopModel.changeOperatingStatus(request.shopStatus());

        ShopModel savedShop = shopRepository.save(shopModel);

        // 같은 상태로 다시 요청한 경우는 바뀐 것이 없으므로 발행하지 않음
        if (previousStatus != savedShop.getShopStatus()) {
            shopEventPublisher.publish(shopEventFactory.statusChanged(savedShop, previousStatus));
        }

        return toShopResponse(savedShop);
    }

    // 추가: [내부] 관리자 심사 승인·정지
    // 영업 상태 변경과 같이 행을 잠그고 바꾸며, 상태가 바뀐 경우에만 저장·이벤트 발행 (Read DB·다른 서비스 반영)
    @Override
    @Transactional
    public InternalShopResponse changeStatusByAdmin(String shopUuid, ShopStatus shopStatus) {
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        ShopStatus previousStatus = shopModel.getShopStatus();

        shopModel.changeStatusByAdmin(shopStatus);

        if (previousStatus == shopModel.getShopStatus()) {
            return InternalShopResponse.from(shopModel);
        }

        ShopModel savedShop = shopRepository.save(shopModel);
        shopEventPublisher.publish(shopEventFactory.statusChanged(savedShop, previousStatus));

        return InternalShopResponse.from(savedShop);
    }

    // 고객센터 정보 조회
    @Override
    public ShopCustomerServiceResponse getCustomerService(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return ShopCustomerServiceResponse.from(shopModel);
    }

    // 고객센터 정보 수정
    @Override
    @Transactional
    public ShopCustomerServiceResponse updateCustomerService(
            String shopUuid,
            ShopCustomerServiceUpdateRequest request
    ) {
        // 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        shopModel.updateCustomerService(
                request.customerServicePhone(),
                request.customerServiceEmail()
        );

        return ShopCustomerServiceResponse.from(shopRepository.save(shopModel));
    }

    // 추가: 쇼핑몰 응답 변환 (로고·배너는 DB의 objectKey로 조회용 임시 URL을 발급해서 담음)
    private ShopResponse toShopResponse(ShopModel shopModel) {
        return ShopResponse.from(
                shopModel,
                shopMediaService.getViewUrl(shopModel.getLogoMediaId()),
                shopMediaService.getViewUrl(shopModel.getBannerMediaId())
        );
    }

    // 추가: 빈 문자열이면 이미지 삭제(null), 아니면 연결 가능한 파일인지 확인 후 내부 미디어 ID 반환
    private Long resolveMediaId(String mediaUuid, String userUuid, MediaPurpose purpose) {
        if (mediaUuid.isBlank()) {
            return null;
        }

        return shopMediaService.getAttachableMediaId(mediaUuid, userUuid, purpose);
    }
}
