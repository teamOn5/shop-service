package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopBusinessInfo;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopBusinessInfoRepositoryImpl implements ShopBusinessInfoRepository {

    private final ShopBusinessInfoJpaRepository shopBusinessInfoJpaRepository;

    // 쇼핑몰 ID로 사업자 정보 조회 (사업자 정보의 기본키가 shop_id)
    @Override
    public Optional<ShopBusinessInfoModel> findByShopId(Long shopId) {
        return shopBusinessInfoJpaRepository.findById(shopId)
                .map(ShopBusinessInfo::toModel);
    }

    // 사업자 등록 번호 중복 여부 확인
    @Override
    public boolean existsByBusinessNumber(String businessNumber) {
        return shopBusinessInfoJpaRepository.existsByBusinessNumber(businessNumber);
    }

    // 수정: 자기 자신을 제외한 사업자 등록 번호 중복 여부 확인 (같은 번호의 행을 잠그고 최신 값으로 확인)
    @Override
    public boolean existsByBusinessNumberAndShopIdNotForUpdate(String businessNumber, Long shopId) {
        return shopBusinessInfoJpaRepository.findAllByBusinessNumberForUpdate(businessNumber)
                .stream()
                .anyMatch(businessInfo -> !businessInfo.getShopId().equals(shopId));
    }

    // 사업자 정보 저장
    @Override
    public ShopBusinessInfoModel save(ShopBusinessInfoModel businessInfoModel) {
        ShopBusinessInfo businessInfo = ShopBusinessInfo.from(businessInfoModel);
        // 수정: UNIQUE(사업자 등록 번호) 위반을 저장하는 자리에서 바로 알 수 있도록 즉시 DB에 반영
        ShopBusinessInfo savedBusinessInfo = shopBusinessInfoJpaRepository.saveAndFlush(businessInfo);

        return savedBusinessInfo.toModel();
    }
}