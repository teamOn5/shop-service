package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCouponCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCouponUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import org.springframework.data.domain.Page;

import java.util.List;

// 수정: Service를 인터페이스와 구현체로 분리하고 Controller와 DTO로 주고받도록 변경
public interface ShopCouponService {

    Page<ShopCouponResponse> getCoupons(String shopUuid, int page, int size);

    ShopCouponResponse createCoupon(String shopUuid, ShopCouponCreateRequest request);

    ShopCouponResponse getCoupon(String shopUuid, String couponUuid);

    ShopCouponResponse updateCoupon(String shopUuid, String couponUuid, ShopCouponUpdateRequest request);

    void deactivateCoupon(String shopUuid, String couponUuid);

    List<ShopCouponResponse> getAvailableCoupons(String shopUuid);
}
