package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopBusinessInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopBusinessInfoServiceImpl implements ShopBusinessInfoService {

    private final ShopFinder shopFinder;
    private final ShopBusinessInfoRepository shopBusinessInfoRepository;

    // 사업자 정보 조회
    @Override
    public ShopBusinessInfoResponse getBusinessInfo(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);
        ShopBusinessInfoModel businessInfoModel = findBusinessInfo(shopModel.getShopId());

        return ShopBusinessInfoResponse.from(shopUuid, businessInfoModel);
    }

    // 사업자 정보 수정 (등록된 정보가 없으면 새로 등록, 수정 시 검증 대기 상태로 변경)
    @Override
    @Transactional
    public ShopBusinessInfoResponse updateBusinessInfo(String shopUuid, ShopBusinessInfoUpdateRequest request) {
        // 수정: 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);
        Long shopId = shopModel.getShopId();

        // 수정: 다른 쇼핑몰이 같은 번호를 동시에 저장해도 중복되지 않도록 같은 번호의 행을 잠그고 확인
        if (shopBusinessInfoRepository.existsByBusinessNumberAndShopIdNotForUpdate(request.businessNumber(), shopId)) {
            throw new IllegalArgumentException("이미 등록된 사업자 등록 번호입니다.");
        }

        Optional<ShopBusinessInfoModel> existingBusinessInfo = shopBusinessInfoRepository.findByShopId(shopId);
        ShopBusinessInfoModel businessInfoModel;

        if (existingBusinessInfo.isPresent()) {
            businessInfoModel = existingBusinessInfo.get();
            businessInfoModel.update(
                    request.businessNumber(),
                    request.businessName(),
                    request.representativeName(),
                    request.businessAddress(),
                    request.ecommerceLicenseNumber(),
                    businessInfoModel.getBusinessCertificateMediaId(),
                    businessInfoModel.getSalesLicenseMediaId()
            );
        } else {
            businessInfoModel = ShopBusinessInfoModel.create(
                    shopId,
                    request.businessNumber(),
                    request.businessName(),
                    request.representativeName(),
                    request.businessAddress(),
                    request.ecommerceLicenseNumber(),
                    null,
                    null
            );
        }

        ShopBusinessInfoModel savedBusinessInfo = shopBusinessInfoRepository.save(businessInfoModel);

        return ShopBusinessInfoResponse.from(shopUuid, savedBusinessInfo);
    }

    // 사업자 정보 인증 요청
    @Override
    @Transactional
    public ShopBusinessInfoResponse requestVerification(String shopUuid) {
        // 수정: 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);
        ShopBusinessInfoModel businessInfoModel = findBusinessInfo(shopModel.getShopId());

        businessInfoModel.requestVerification();

        ShopBusinessInfoModel savedBusinessInfo = shopBusinessInfoRepository.save(businessInfoModel);

        return ShopBusinessInfoResponse.from(shopUuid, savedBusinessInfo);
    }

    private ShopBusinessInfoModel findBusinessInfo(Long shopId) {
        return shopBusinessInfoRepository.findByShopId(shopId)
                .orElseThrow(() -> new IllegalArgumentException("등록된 사업자 정보가 없습니다."));
    }
}
