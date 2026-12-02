package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCouponCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCouponUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import org.springframework.data.domain.Page;

import java.util.List;

// Service 인터페이스
public interface ShopCouponService {

    // 쇼핑몰 쿠폰 목록 조회
    Page<ShopCouponResponse> getCoupons(String shopUuid, int page, int size);

    // 쿠폰 등록
    ShopCouponResponse createCoupon(String shopUuid, ShopCouponCreateRequest request);

    // 쿠폰 단건 조회
    ShopCouponResponse getCoupon(String shopUuid, String couponUuid);

    // 수정: 사용자용 쿠폰 상세 조회 추가 (비활성화된 쿠폰은 조회 불가)
    ShopCouponResponse getActiveCoupon(String shopUuid, String couponUuid);

    // 다른 서비스에 제공하는 쿠폰 상세 조회 (쇼핑몰 UUID 없이 쿠폰 UUID로 조회)
    ShopCouponResponse getCouponForInternal(String couponUuid);

    // 쿠폰 수정
    ShopCouponResponse updateCoupon(
            String shopUuid,
            String couponUuid,
            ShopCouponUpdateRequest request
    );

    // 쿠폰 비활성화
    void deactivateCoupon(String shopUuid, String couponUuid);

    // 발급 가능한 쿠폰 목록 조회
    List<ShopCouponResponse> getAvailableCoupons(String shopUuid);
}