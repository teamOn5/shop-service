package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopBusinessInfo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShopBusinessInfoJpaRepository extends JpaRepository<ShopBusinessInfo, Long> {

    boolean existsByBusinessNumber(String businessNumber);

    // 수정: 서로 다른 쇼핑몰이 같은 사업자 번호를 동시에 등록하지 못하도록 같은 번호의 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from ShopBusinessInfo b where b.businessNumber = :businessNumber")
    List<ShopBusinessInfo> findAllByBusinessNumberForUpdate(@Param("businessNumber") String businessNumber);
}
