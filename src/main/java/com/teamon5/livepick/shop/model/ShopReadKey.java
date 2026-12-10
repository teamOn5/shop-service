package com.teamon5.livepick.shop.model;

// 추가: Read DB 문서의 식별자만 담은 값 (백필에서 MySQL에 없는 고아 문서를 찾을 때 사용)
public record ShopReadKey(
        Long shopId,
        String shopUuid
) {
}
