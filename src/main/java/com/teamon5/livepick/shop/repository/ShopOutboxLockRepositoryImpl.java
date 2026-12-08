package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopOutboxLock;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopOutboxLockRepositoryImpl implements ShopOutboxLockRepository {

    private final ShopOutboxLockJpaRepository shopOutboxLockJpaRepository;

    // 잠금 행이 없으면 만듦
    // 여러 서버가 동시에 만들려고 해도 기본 키(lock_name)로 하나만 생기고, 나머지는 무시
    @Override
    public void createIfAbsent(String lockName) {
        if (shopOutboxLockJpaRepository.existsById(lockName)) {
            return;
        }

        try {
            shopOutboxLockJpaRepository.saveAndFlush(ShopOutboxLock.of(lockName));
        } catch (DataIntegrityViolationException exception) {
            // 다른 서버가 먼저 만든 경우
        }
    }

    // 잠금 행을 잠금
    @Override
    public void lock(String lockName) {
        shopOutboxLockJpaRepository.findByLockNameForUpdate(lockName)
                .orElseThrow(() -> new IllegalStateException("Outbox 잠금 행이 없습니다: " + lockName));
    }
}
