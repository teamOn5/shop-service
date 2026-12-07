
package com.teamon5.livepick.shop.model;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShopListReadModel {

    private Long shopId;
    private String shopUuid;
    private String shopName;
    private String shopDescription;
    private ShopStatus shopStatus;
    private String logoKey;
    private String bannerKey;
    private List<String> categoryList;
    private Long productCount;
    private Long likeCount;
    private Long subscriberCount;
    private LocalDateTime updatedAt;

    // 저장 전 필수값 확인 및 기본값 설정 (shop_list_read의 NOT NULL, DEFAULT 0 기준)
    public void prepareForSave() {
        if (shopId == null) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "쇼핑몰 ID는 필수입니다.");
        }

        if (shopUuid == null || shopUuid.isBlank()) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "쇼핑몰 UUID는 필수입니다.");
        }

        if (shopName == null || shopName.isBlank()) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "쇼핑몰 이름은 필수입니다.");
        }

        if (shopStatus == null) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "쇼핑몰 운영 상태는 필수입니다.");
        }

        if (categoryList == null) {
            categoryList = List.of();
        }

        if (productCount == null) {
            productCount = 0L;
        }

        if (likeCount == null) {
            likeCount = 0L;
        }

        if (subscriberCount == null) {
            subscriberCount = 0L;
        }

        updatedAt = LocalDateTime.now();
    }
}
