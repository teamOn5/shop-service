package com.teamon5.livepick.shop.repository;

public interface ShopOutboxLockRepository {

    // 잠금 행이 없으면 만듦 (트랜잭션 밖에서 호출)
    void createIfAbsent(String lockName);

    // 잠금 행을 잠금 (트랜잭션이 끝날 때까지 다른 Relay는 대기)
    void lock(String lockName);
}
