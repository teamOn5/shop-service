package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopBusinessInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopBusinessInfoJpaRepository extends JpaRepository<ShopBusinessInfo, Long> {

    boolean existsByBusinessNumber(String businessNumber);

    // 수정: 자기 자신을 제외한 사업자 번호 중복 확인
    boolean existsByBusinessNumberAndShopIdNot(String businessNumber, Long shopId);
}
