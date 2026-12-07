package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.response.MyShopListResponse;
import com.teamon5.livepick.shop.dto.response.ShopMemberResponse;

import java.util.List;

public interface ShopMemberService {

    // 쇼핑몰 구성원 목록 (오너가 맨 앞, 나머지는 참여 순서)
    List<ShopMemberResponse> getMembers(String shopUuid);

    // 직원 삭제 (오너는 삭제 불가)
    void removeMember(String shopUuid, String targetUserUuid, String ownerUserUuid);

    // 내 쇼핑몰 목록 (오너로 운영 중 / 직원으로 참여 중)
    MyShopListResponse getMyShops(String userUuid);
}
