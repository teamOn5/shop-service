package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopMedia;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShopMediaJpaRepository extends JpaRepository<ShopMedia, Long> {

    Optional<ShopMedia> findFirstByMediaUuid(String mediaUuid);

    // 업로드 완료 요청이 동시에 들어와도 한 번만 처리되도록 미디어 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from ShopMedia m where m.mediaUuid = :mediaUuid")
    Optional<ShopMedia> findByMediaUuidForUpdate(@Param("mediaUuid") String mediaUuid);
}
