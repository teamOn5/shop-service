package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopOutboxModel;

import java.util.List;

public interface ShopOutboxRepository {

    // 이벤트 저장 (event_id가 같은 이벤트는 DB UNIQUE로 막힘)
    ShopOutboxModel save(ShopOutboxModel outboxModel);

    // 보내지 않은 이벤트를 저장 순서대로 최대 limit개 조회
    List<ShopOutboxModel> findPending(int limit);

    // 보내지 않은 이벤트가 있는지
    boolean existsPending();
}
