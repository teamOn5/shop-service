package com.teamon5.livepick.shop.dto.response;

import java.util.List;

// 판매자(오너, 직원) 대시보드에 보여줄 쇼핑몰 요약 정보
public record ShopDashboardResponse(
        ShopResponse shop,
        List<String> categoryIds,
        long subscriberCount,
        long couponCount,
        long availableCouponCount,
        long noticeCount,
        List<ShopNoticeResponse> recentNotices
) {
}
