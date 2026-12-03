package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
import com.teamon5.livepick.shop.dto.response.InternalShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopCustomerServiceResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopServiceImpl implements ShopService {

    private final ShopRepository shopRepository;
    private final ShopFinder shopFinder;

    // 쇼핑몰 정보 조회
    @Override
    public ShopResponse getShop(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return ShopResponse.from(shopModel);
    }

    // 사용자 화면용 쇼핑몰 정보 조회 (승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 처리)
    @Override
    public ShopResponse getShopForUser(String shopUuid) {
        ShopModel shopModel = shopFinder.getVisibleShop(shopUuid);

        return ShopResponse.from(shopModel);
    }

    // 다른 서비스에 제공하는 쇼핑몰 식별자·운영 상태 조회
    @Override
    public InternalShopResponse getShopForInternal(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return InternalShopResponse.from(shopModel);
    }

    // 쇼핑몰 기본 정보 수정
    @Override
    @Transactional
    public ShopResponse updateShop(String shopUuid, ShopUpdateRequest request) {
        // 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        shopModel.updateInfo(
                request.shopName(),
                request.shopDescription(),
                request.shopUrl(),
                request.shopAddress()
        );

        return ShopResponse.from(shopRepository.save(shopModel));
    }

    // 쇼핑몰 영업 상태 변경 (영업 / 휴업)
    @Override
    @Transactional
    public ShopResponse changeOperatingStatus(String shopUuid, ShopOperatingStatusRequest request) {
        // 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        shopModel.changeOperatingStatus(request.shopStatus());

        return ShopResponse.from(shopRepository.save(shopModel));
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
}