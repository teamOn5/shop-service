package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopServiceImpl implements ShopService {

    private final ShopRepository shopRepository;
    private final ShopFinder shopFinder;
    private final ShopMediaService shopMediaService;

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
            return toShopResponse(shopRepository.save(shopModel));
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

        shopModel.changeOperatingStatus(request.shopStatus());

        return toShopResponse(shopRepository.save(shopModel));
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
