package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.model.ShopReadSyncResult;

// MongoDB Read DB(shop_list_read) 동기화
// 이벤트는 "이 쇼핑몰이 바뀌었다"는 신호로만 쓰고, 값은 항상 MySQL 원본에서 다시 읽어 반영
public interface ShopReadSyncService {

    ShopReadSyncResult syncShop(String shopUuid);
}
