package com.teamon5.livepick.shop.event;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.shop.ShopEvent;
import com.teamon5.livepick.shop.model.ShopOutboxModel;
import com.teamon5.livepick.shop.repository.ShopOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// 쇼핑몰 이벤트 발행 (Transactional Outbox)
// Kafka로 바로 보내지 않고 Outbox에 저장만 함 → 업무 트랜잭션이 롤백되면 이벤트도 함께 사라짐
// MANDATORY: 반드시 업무 트랜잭션 안에서 호출해야 함 (트랜잭션 밖에서 부르면 예외)
@Component
@RequiredArgsConstructor
public class ShopEventPublisher {

    private final ShopOutboxRepository shopOutboxRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(ShopEvent payload) {
        EventEnvelope<ShopEvent> envelope = EventEnvelope.of(payload);

        shopOutboxRepository.save(ShopOutboxModel.pending(envelope, EventJson.toJson(envelope)));
    }
}
