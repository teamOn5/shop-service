package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopNoticeCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopNoticeUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import org.springframework.data.domain.Page;

public interface ShopNoticeService {

    Page<ShopNoticeResponse> getNotices(String shopUuid, int page, int size);

    ShopNoticeResponse createNotice(String shopUuid, ShopNoticeCreateRequest request);

    ShopNoticeResponse getNotice(String shopUuid, String noticeUuid);

    ShopNoticeResponse updateNotice(String shopUuid, String noticeUuid, ShopNoticeUpdateRequest request);

    void deleteNotice(String shopUuid, String noticeUuid);

    // 사용자 화면용 공지 목록·상세 조회 (영업·휴업 쇼핑몰만)
    Page<ShopNoticeResponse> getNoticesForUser(String shopUuid, int page, int size);

    ShopNoticeResponse getNoticeForUser(String shopUuid, String noticeUuid);
}
