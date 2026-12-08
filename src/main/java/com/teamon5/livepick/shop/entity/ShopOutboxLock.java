package com.teamon5.livepick.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Outbox Relay 실행 잠금용 행
// 서버가 여러 대여도 이 행을 잠근 Relay 하나만 전송하도록 해서 중복 전송과 순서 뒤바뀜을 막음
// (Outbox 행 자체를 잠그지 않으므로 업무 트랜잭션의 이벤트 저장은 기다리지 않음)
@Entity
@Table(name = "shop_outbox_lock")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopOutboxLock {

    @Id
    @Column(name = "lock_name", nullable = false, length = 50)
    private String lockName;

    private ShopOutboxLock(String lockName) {
        this.lockName = lockName;
    }

    public static ShopOutboxLock of(String lockName) {
        return new ShopOutboxLock(lockName);
    }
}
