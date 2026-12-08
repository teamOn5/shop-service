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

    // 쇼핑몰(aggregate)의 가장 최근 이벤트 번호 (이벤트가 없으면 0)
    // 같은 쇼핑몰의 변경은 쇼핑몰 행 잠금으로 순서대로 처리되므로 이 값은 계속 커짐 → Read DB 동기화 버전으로 사용
    long findLatestOutboxId(String aggregateUuid);
}
