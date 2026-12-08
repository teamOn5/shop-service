package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.model.ShopOutboxModel;

import java.time.LocalDateTime;
import java.util.Collection;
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

    // 정리할 SENT 이벤트 번호 (sentBefore 이전에 보냄 + 쇼핑몰별 가장 최근 행 제외), 오래된 순서로 최대 limit개
    List<Long> findCleanupTargetIds(LocalDateTime sentBefore, int limit);

    // SENT 이벤트 삭제 (SENT가 아닌 행은 지우지 않음), 삭제한 개수 반환
    int deleteSent(Collection<Long> outboxIds);

    // lastOutboxId 다음부터 FAILED 이벤트를 저장 순서대로 최대 limit개 조회
    List<ShopOutboxModel> findFailedAfter(long lastOutboxId, int limit);

    // 이벤트 ID로 조회 (저장 순서대로)
    List<ShopOutboxModel> findByEventIds(Collection<String> eventIds);

    // FAILED 이벤트를 PENDING으로 되돌림 (재시도 횟수 초기화, 이벤트 ID·payload 유지), 실제로 바뀌었으면 true
    boolean resetFailedToPending(long outboxId);

    // 같은 쇼핑몰에서 이 이벤트보다 나중 이벤트가 이미 전송됐는지 (재처리하면 순서가 뒤바뀌는지 확인용)
    boolean existsNewerSent(String aggregateUuid, long outboxId);
}
