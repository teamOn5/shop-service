package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// 여러 Service에서 공통으로 사용하는 쇼핑몰 조회
@Component
@RequiredArgsConstructor
public class ShopFinder {

    private final ShopRepository shopRepository;

    // 삭제되지 않은 쇼핑몰 조회
    public ShopModel getShop(String shopUuid) {
        return shopRepository.findByShopUuid(shopUuid)
                .filter(shopModel -> !shopModel.isDeleted())
                .orElseThrow(() -> new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));
    }

    // 사용자 화면용 쇼핑몰 조회 (승인 대기·정지 쇼핑몰은 없는 쇼핑몰과 똑같이 처리)
    public ShopModel getVisibleShop(String shopUuid) {
        return shopRepository.findByShopUuid(shopUuid)
                .filter(ShopModel::isVisibleToUser)
                .orElseThrow(() -> new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));
    }

    // 수정: 쇼핑몰 정보를 수정할 때 사용 (트랜잭션이 끝날 때까지 다른 수정 요청은 대기)
    public ShopModel getShopForUpdate(String shopUuid) {
        return shopRepository.findByShopUuidForUpdate(shopUuid)
                .filter(shopModel -> !shopModel.isDeleted())
                .orElseThrow(() -> new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));
    }

    // 추가: 쇼핑몰 ID로 행을 잠그고 조회 (초대코드 참여처럼 쇼핑몰 ID만 알 때)
    public ShopModel getShopForUpdate(Long shopId) {
        return shopRepository.findByShopIdForUpdate(shopId)
                .filter(shopModel -> !shopModel.isDeleted())
                .orElseThrow(() -> new BusinessException(ShopErrorCode.SHOP_NOT_FOUND));
    }
}
