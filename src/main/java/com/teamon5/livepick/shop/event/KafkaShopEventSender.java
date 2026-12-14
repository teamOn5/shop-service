package com.teamon5.livepick.shop.event;

import com.teamon5.livepick.shop.config.ShopKafkaSendTimeouts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.errors.RecordTooLargeException;
import org.apache.kafka.common.errors.SerializationException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// Kafka 전송 (메시지 key = aggregate_uuid → 같은 쇼핑몰 이벤트는 같은 파티션으로 가서 순서 유지)
// 전송 결과를 send-wait-ms까지 기다림 (delivery.timeout.ms보다 길어서 Producer가 성공/실패를 확정한 결과를 받음)
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaShopEventSender implements ShopEventSender {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ShopKafkaSendTimeouts sendTimeouts;

    @Override
    public void send(String topic, String key, String payload) {
        try {
            // 브로커가 받았다고 응답할 때까지 기다려야 SENT로 바꿀 수 있음
            SendResult<String, String> result = kafkaTemplate.send(topic, key, payload)
                    .get(sendTimeouts.sendWaitMs(), TimeUnit.MILLISECONDS);
            logSuccess(result);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ShopEventSendException("Kafka 전송이 중단되었습니다.", true, exception);
        } catch (TimeoutException exception) {
            // 설정 검사로 이 경우는 생기지 않아야 함. 생기면 Producer가 아직 보내는 중일 수 있어 중복 전송 가능
            log.warn("Kafka 전송 결과를 {}ms 안에 받지 못했습니다. Producer가 늦게 전송하면 재시도와 함께 중복 전송될 수 있습니다. key={}",
                    sendTimeouts.sendWaitMs(), key);
            throw new ShopEventSendException("Kafka 전송 결과 대기 시간을 초과했습니다.", true, exception);
        } catch (ExecutionException exception) {
            throw toSendException(exception.getCause() == null ? exception : exception.getCause());
        } catch (RuntimeException exception) {
            // send() 호출 자체가 실패한 경우 (직렬화 실패, Producer 생성 실패 등)
            throw toSendException(exception);
        }
    }

    // 메시지 자체 문제로 다시 보내도 실패하는 오류만 영구 오류로 분류
    // 권한·토픽 설정 오류는 모든 이벤트가 똑같이 실패하므로 재시도로 둬서, 한 번에 모든 이벤트가 FAILED가 되지 않도록 함
    static boolean isPermanent(Throwable exception) {
        for (Throwable current = exception; current != null; current = current.getCause()) {
            if (current instanceof RecordTooLargeException || current instanceof SerializationException) {
                return true;
            }

            if (current.getCause() == current) {
                break;
            }
        }

        return false;
    }

    private static ShopEventSendException toSendException(Throwable exception) {
        boolean permanent = isPermanent(exception);
        String message = (permanent
                ? "Kafka 전송에 실패했습니다. (다시 보내도 실패하는 오류)"
                : "Kafka 전송에 실패했습니다.")
                + " 원인: " + describe(rootCause(exception));

        return new ShopEventSendException(message, !permanent, exception);
    }

    // Spring이 감싼 예외 안쪽의 실제 Kafka 오류 (Outbox last_error에 남기기 위해)
    private static Throwable rootCause(Throwable exception) {
        Throwable current = exception;

        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }

        return current;
    }

    private static String describe(Throwable exception) {
        return exception.getClass().getSimpleName() + ": " + exception.getMessage();
    }

    private static void logSuccess(SendResult<String, String> result) {
        if (!log.isDebugEnabled() || result == null) {
            return;
        }

        RecordMetadata metadata = result.getRecordMetadata();
        log.debug("Kafka 전송 완료: topic={}, partition={}, offset={}, key={}",
                metadata.topic(), metadata.partition(), metadata.offset(), result.getProducerRecord().key());
    }
}
