package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCustomerServiceUpdateRequest;
import com.teamon5.livepick.shop.dto.request.ShopOperatingStatusRequest;
import com.teamon5.livepick.shop.dto.request.ShopUpdateRequest;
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

    // 쇼핑몰 기본 정보 수정
    @Override
    @Transactional
    public ShopResponse updateShop(String shopUuid, ShopUpdateRequest request) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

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
        ShopModel shopModel = shopFinder.getShop(shopUuid);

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
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        shopModel.updateCustomerService(request.customerServicePhone(), request.customerServiceEmail());

        return ShopCustomerServiceResponse.from(shopRepository.save(shopModel));
    }
}
