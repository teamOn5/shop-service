package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopDashboardResponse;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.dto.response.ShopResponse;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopNoticeRepository;
import com.teamon5.livepick.shop.repository.ShopSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopDashboardServiceImpl implements ShopDashboardService {

    private static final int RECENT_NOTICE_COUNT = 5;

    private final ShopFinder shopFinder;
    private final ShopSubscriptionRepository shopSubscriptionRepository;
    private final ShopNoticeRepository shopNoticeRepository;
    private final ShopMediaService shopMediaService;

    // 대시보드 조회 (쇼핑몰 정보, 구독자 수, 최근 공지)
    @Override
    public ShopDashboardResponse getDashboard(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);
        Long shopId = shopModel.getShopId();

        // 수정: 상단 고정 공지가 아니라 최근 게시된 공지 순서로 조회
        List<ShopNoticeResponse> recentNotices = shopNoticeRepository
                .findRecentByShopId(shopId, RECENT_NOTICE_COUNT)
                .stream()
                .map(ShopNoticeResponse::from)
                .toList();

        return new ShopDashboardResponse(
                // 수정: 로고·배너 조회용 임시 URL 포함
                ShopResponse.from(
                        shopModel,
                        shopMediaService.getViewUrl(shopModel.getLogoMediaId()),
                        shopMediaService.getViewUrl(shopModel.getBannerMediaId())
                ),
                shopSubscriptionRepository.countActiveByShopId(shopId),
                shopNoticeRepository.countByShopId(shopId),
                recentNotices
        );
    }
}
