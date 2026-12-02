package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopAdminServiceImpl implements ShopAdminService {

    private final ShopFinder shopFinder;
    private final ShopAdminRepository shopAdminRepository;

    // 요청한 사용자의 쇼핑몰 관리자 역할(OWNER, STAFF) 조회
    // 관리자가 아닌 사용자는 로그인(Gateway)에서 막지만, 역할을 찾을 수 없으면 응답에 넣을 값이 없으므로 예외 처리
    @Override
    public ShopAdminRole getSellerRole(String shopUuid, String userUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopAdminRepository.findActiveByShopIdAndUserUuid(shopModel.getShopId(), userUuid)
                .map(ShopAdminModel::getAdminRole)
                .orElseThrow(() -> new IllegalArgumentException("쇼핑몰 관리자 정보를 찾을 수 없습니다."));
    }
}
