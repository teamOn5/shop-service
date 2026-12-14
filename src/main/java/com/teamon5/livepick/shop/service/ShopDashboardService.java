package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.ShopDashboardResponse;

public interface ShopDashboardService {

    ShopDashboardResponse getDashboard(String shopUuid);
}
