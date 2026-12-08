package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutboxLock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShopOutboxLockJpaRepository extends JpaRepository<ShopOutboxLock, String> {

    // 다른 서버의 Relay가 끝날 때까지 기다렸다가 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from ShopOutboxLock l where l.lockName = :lockName")
    Optional<ShopOutboxLock> findByLockNameForUpdate(@Param("lockName") String lockName);
}
