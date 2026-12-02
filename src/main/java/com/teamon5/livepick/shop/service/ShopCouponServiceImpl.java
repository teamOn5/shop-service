package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.ShopCouponCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopCouponUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopCouponResponse;
import com.teamon5.livepick.shop.model.ShopCouponModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopCouponServiceImpl implements ShopCouponService {

    private final ShopFinder shopFinder;
    private final ShopCouponRepository shopCouponRepository;

    // 쿠폰 목록 조회 (최신 등록순)
    @Override
    public Page<ShopCouponResponse> getCoupons(String shopUuid, int page, int size) {
        PageRequestValidator.validate(page, size);

        ShopModel shopModel = shopFinder.getShop(shopUuid);

        List<ShopCouponResponse> coupons = shopCouponRepository.findAllByShopId(shopModel.getShopId(), page, size)
                .stream()
                .map(ShopCouponResponse::from)
                .toList();

        long totalCount = shopCouponRepository.countByShopId(shopModel.getShopId());

        return new PageImpl<>(coupons, PageRequest.of(page, size), totalCount);
    }

    // 쿠폰 등록 (일반 쿠폰, 라이브 쿠폰)
    @Override
    @Transactional
    public ShopCouponResponse createCoupon(String shopUuid, ShopCouponCreateRequest request) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        ShopCouponModel couponModel = ShopCouponModel.create(
                shopModel.getShopId(),
                request.couponName(),
                request.couponDescription(),
                request.discountType(),
                request.discountAmount(),
                request.discountRate(),
                request.maxDiscountAmount(),
                request.minimumOrderAmount(),
                request.requiredLiveViewerCount(),
                request.totalQuantity(),
                request.perUserLimit(),
                request.startAt(),
                request.endAt()
        );

        return ShopCouponResponse.from(shopCouponRepository.save(couponModel));
    }

    // 쿠폰 상세 조회
    @Override
    public ShopCouponResponse getCoupon(String shopUuid, String couponUuid) {
        ShopCouponModel couponModel = findCoupon(shopUuid, couponUuid);

        return ShopCouponResponse.from(couponModel);
    }

    // 수정: 사용자용 쿠폰 상세 조회 (비활성화된 쿠폰은 사용자에게 보이지 않음)
    @Override
    public ShopCouponResponse getActiveCoupon(String shopUuid, String couponUuid) {
        ShopCouponModel couponModel = findCoupon(shopUuid, couponUuid);

        if (!Boolean.TRUE.equals(couponModel.getIsActive())) {
            throw new IllegalArgumentException("존재하지 않는 쿠폰입니다.");
        }

        return ShopCouponResponse.from(couponModel);
    }

    // 다른 서비스에 제공하는 쿠폰 상세 조회 (쇼핑몰 UUID 없이 쿠폰 UUID로 조회)
    @Override
    public ShopCouponResponse getCouponForInternal(String couponUuid) {
        ShopCouponModel couponModel = shopCouponRepository.findByCouponUuid(couponUuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));

        return ShopCouponResponse.from(couponModel);
    }

    // 쿠폰 수정
    @Override
    @Transactional
    public ShopCouponResponse updateCoupon(String shopUuid, String couponUuid, ShopCouponUpdateRequest request) {
        // 비활성화·발급과 동시에 들어와도 최신 상태를 덮어쓰지 않도록 쿠폰 행을 잠그고 조회
        ShopCouponModel couponModel = findCouponForUpdate(shopUuid, couponUuid);

        couponModel.update(
                request.couponName(),
                request.couponDescription(),
                request.discountType(),
                request.discountAmount(),
                request.discountRate(),
                request.maxDiscountAmount(),
                request.minimumOrderAmount(),
                request.requiredLiveViewerCount(),
                request.totalQuantity(),
                request.perUserLimit(),
                request.startAt(),
                request.endAt()
        );

        return ShopCouponResponse.from(shopCouponRepository.save(couponModel));
    }

    // 쿠폰 비활성화 (이미 발급된 쿠폰이 있을 수 있어 삭제 대신 비활성화)
    @Override
    @Transactional
    public void deactivateCoupon(String shopUuid, String couponUuid) {
        // 수정과 동시에 들어와도 순서대로 처리되도록 쿠폰 행을 잠그고 조회
        ShopCouponModel couponModel = findCouponForUpdate(shopUuid, couponUuid);

        couponModel.deactivate();

        shopCouponRepository.save(couponModel);
    }

    // 현재 다운로드 가능한 쿠폰 목록 조회
    @Override
    public List<ShopCouponResponse> getAvailableCoupons(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopCouponRepository.findIssuableByShopId(shopModel.getShopId(), LocalDateTime.now())
                .stream()
                .map(ShopCouponResponse::from)
                .toList();
    }

    // 해당 쇼핑몰의 쿠폰 조회
    private ShopCouponModel findCoupon(String shopUuid, String couponUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopCouponRepository.findByCouponUuid(couponUuid)
                .filter(couponModel -> couponModel.getShopId().equals(shopModel.getShopId()))
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));
    }

    // 수정·비활성화용으로 해당 쇼핑몰의 쿠폰을 잠그고 조회
    private ShopCouponModel findCouponForUpdate(String shopUuid, String couponUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopCouponRepository.findByCouponUuidForUpdate(couponUuid)
                .filter(couponModel -> couponModel.getShopId().equals(shopModel.getShopId()))
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));
    }
}