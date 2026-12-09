package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopOperatorResponse;
import java.util.List;
import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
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
                .orElseThrow(() -> new BusinessException(ShopErrorCode.NOT_SHOP_ADMIN));
    }

    // 추가: 오너 전용 기능(초대코드 조회·재설정, 직원 목록·삭제)에서 사용
    // 직원이 프론트 화면을 거치지 않고 API를 직접 호출해도 서버에서 막음
    @Override
    public ShopAdminRole getOwnerRole(String shopUuid, String userUuid) {
        ShopAdminRole sellerRole = getSellerRole(shopUuid, userUuid);

        if (sellerRole != ShopAdminRole.OWNER) {
            throw new BusinessException(ShopErrorCode.OWNER_ONLY);
        }

        return sellerRole;
    }

    // 추가: [내부] 쇼핑몰 관리자(오너·직원) 목록 - 활동 중인 관리자만, 관리자 ID 순
    @Override
    public List<ShopOperatorResponse> getOperators(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopAdminRepository.findAllActiveByShopId(shopModel.getShopId()).stream()
                .map(adminModel -> ShopOperatorResponse.of(shopModel.getShopUuid(), adminModel))
                .toList();
    }
}
