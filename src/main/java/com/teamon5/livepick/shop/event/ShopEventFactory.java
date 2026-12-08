package com.teamon5.livepick.shop.event;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.event.shop.ShopCreatedEvent;
import com.msa.common.event.shop.ShopStatusChangedEvent;
import com.msa.common.event.shop.ShopSubscribedEvent;
import com.msa.common.event.shop.ShopUnsubscribedEvent;
import com.msa.common.event.shop.ShopUpdatedEvent;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import com.teamon5.livepick.shop.service.ShopMediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

// 쇼핑몰 모델 → common-event 쇼핑몰 이벤트 payload 변환
@Component
@RequiredArgsConstructor
public class ShopEventFactory {

    private final ShopMediaService shopMediaService;

    // 쇼핑몰 개설 신청 (최초 상태 PENDING)
    public ShopCreatedEvent created(ShopModel shopModel, String ownerUuid) {
        return new ShopCreatedEvent(
                toUuid(shopModel.getShopUuid(), "shopUuid"),
                toUuid(ownerUuid, "ownerUuid"),
                shopModel.getShopName(),
                shopModel.getShopStatus().name(),
                orNow(shopModel.getCreatedAt())
        );
    }

    // 쇼핑몰 정보 수정 (이름, 소개, 로고, 배너)
    // 임시 조회 URL은 만료되므로 로고·배너는 만료되지 않는 S3 objectKey를 담음 (팀 협의 전 임시 결정)
    public ShopUpdatedEvent updated(ShopModel shopModel) {
        return new ShopUpdatedEvent(
                toUuid(shopModel.getShopUuid(), "shopUuid"),
                shopModel.getShopName(),
                shopModel.getShopDescription(),
                shopMediaService.getObjectKey(shopModel.getLogoMediaId()),
                shopMediaService.getObjectKey(shopModel.getBannerMediaId()),
                orNow(shopModel.getUpdatedAt())
        );
    }

    // 쇼핑몰 상태 변경 (변경 전·후 상태)
    public ShopStatusChangedEvent statusChanged(ShopModel shopModel, ShopStatus previousStatus) {
        return new ShopStatusChangedEvent(
                toUuid(shopModel.getShopUuid(), "shopUuid"),
                previousStatus.name(),
                shopModel.getShopStatus().name(),
                orNow(shopModel.getUpdatedAt())
        );
    }

    // 쇼핑몰 구독
    public ShopSubscribedEvent subscribed(String shopUuid, String userUuid, LocalDateTime subscribedAt) {
        return new ShopSubscribedEvent(
                toUuid(shopUuid, "shopUuid"),
                toUuid(userUuid, "userUuid"),
                orNow(subscribedAt)
        );
    }

    // 쇼핑몰 구독 취소
    public ShopUnsubscribedEvent unsubscribed(String shopUuid, String userUuid, LocalDateTime unsubscribedAt) {
        return new ShopUnsubscribedEvent(
                toUuid(shopUuid, "shopUuid"),
                toUuid(userUuid, "userUuid"),
                orNow(unsubscribedAt)
        );
    }

    // 이벤트의 식별자는 UUID 형식이어야 함 (형식이 다르면 400, 업무 트랜잭션도 함께 롤백)
    private static UUID toUuid(String value, String fieldName) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, fieldName + " 형식이 올바르지 않습니다.");
        }
    }

    private static LocalDateTime orNow(LocalDateTime value) {
        return value == null ? LocalDateTime.now() : value;
    }
}
