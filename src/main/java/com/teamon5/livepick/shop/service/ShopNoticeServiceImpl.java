package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.ShopNoticeCreateRequest;
import com.teamon5.livepick.shop.dto.request.ShopNoticeUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopNoticeResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.ShopNoticeModel;
import com.teamon5.livepick.shop.repository.ShopNoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopNoticeServiceImpl implements ShopNoticeService {

    private final ShopFinder shopFinder;
    private final ShopNoticeRepository shopNoticeRepository;

    // 공지 목록 조회 (상단 고정 우선, 최신 게시순)
    @Override
    public Page<ShopNoticeResponse> getNotices(String shopUuid, int page, int size) {
        PageRequestValidator.validate(page, size);

        return findNotices(shopFinder.getShop(shopUuid), page, size);
    }

    // 사용자 화면용 공지 목록 조회 (승인 대기·정지 쇼핑몰은 없는 쇼핑몰로 처리)
    @Override
    public Page<ShopNoticeResponse> getNoticesForUser(String shopUuid, int page, int size) {
        PageRequestValidator.validate(page, size);

        return findNotices(shopFinder.getVisibleShop(shopUuid), page, size);
    }

    // 사용자 화면용 공지 상세 조회
    @Override
    public ShopNoticeResponse getNoticeForUser(String shopUuid, String noticeUuid) {
        ShopModel shopModel = shopFinder.getVisibleShop(shopUuid);

        return shopNoticeRepository.findByNoticeUuid(noticeUuid)
                .filter(noticeModel -> noticeModel.getShopId().equals(shopModel.getShopId()))
                .filter(noticeModel -> !noticeModel.isDeleted())
                .map(ShopNoticeResponse::from)
                .orElseThrow(() -> new BusinessException(ShopErrorCode.NOTICE_NOT_FOUND));
    }

    // 쇼핑몰의 공지 목록 조회 (상단 고정 우선, 최신 게시순)
    private Page<ShopNoticeResponse> findNotices(ShopModel shopModel, int page, int size) {
        List<ShopNoticeResponse> notices = shopNoticeRepository.findAllByShopId(shopModel.getShopId(), page, size)
                .stream()
                .map(ShopNoticeResponse::from)
                .toList();
        long totalCount = shopNoticeRepository.countByShopId(shopModel.getShopId());

        return new PageImpl<>(notices, PageRequest.of(page, size), totalCount);
    }

    // 공지 등록
    @Override
    @Transactional
    public ShopNoticeResponse createNotice(String shopUuid, ShopNoticeCreateRequest request) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        ShopNoticeModel noticeModel = ShopNoticeModel.create(
                shopModel.getShopId(),
                request.noticeTitle(),
                request.noticeContent(),
                request.isPinned()
        );

        return ShopNoticeResponse.from(shopNoticeRepository.save(noticeModel));
    }

    // 공지 상세 조회
    @Override
    public ShopNoticeResponse getNotice(String shopUuid, String noticeUuid) {
        ShopNoticeModel noticeModel = findNotice(shopUuid, noticeUuid);

        return ShopNoticeResponse.from(noticeModel);
    }

    // 공지 수정
    @Override
    @Transactional
    public ShopNoticeResponse updateNotice(String shopUuid, String noticeUuid, ShopNoticeUpdateRequest request) {
        // 수정: 삭제와 동시에 들어와도 삭제된 공지가 되살아나지 않도록 공지 행을 잠그고 조회
        ShopNoticeModel noticeModel = findNoticeForUpdate(shopUuid, noticeUuid);

        noticeModel.update(request.noticeTitle(), request.noticeContent(), request.isPinned());

        return ShopNoticeResponse.from(shopNoticeRepository.save(noticeModel));
    }

    // 공지 삭제 (삭제 일시 기록)
    @Override
    @Transactional
    public void deleteNotice(String shopUuid, String noticeUuid) {
        // 수정: 수정과 동시에 들어와도 순서대로 처리되도록 공지 행을 잠그고 조회
        ShopNoticeModel noticeModel = findNoticeForUpdate(shopUuid, noticeUuid);

        noticeModel.delete();

        shopNoticeRepository.save(noticeModel);
    }

    // 해당 쇼핑몰의 삭제되지 않은 공지 조회
    private ShopNoticeModel findNotice(String shopUuid, String noticeUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopNoticeRepository.findByNoticeUuid(noticeUuid)
                .filter(noticeModel -> noticeModel.getShopId().equals(shopModel.getShopId()))
                .filter(noticeModel -> !noticeModel.isDeleted())
                .orElseThrow(() -> new BusinessException(ShopErrorCode.NOTICE_NOT_FOUND));
    }

    // 수정: 수정·삭제용으로 해당 쇼핑몰의 삭제되지 않은 공지를 잠그고 조회
    private ShopNoticeModel findNoticeForUpdate(String shopUuid, String noticeUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopNoticeRepository.findByNoticeUuidForUpdate(noticeUuid)
                .filter(noticeModel -> noticeModel.getShopId().equals(shopModel.getShopId()))
                .filter(noticeModel -> !noticeModel.isDeleted())
                .orElseThrow(() -> new BusinessException(ShopErrorCode.NOTICE_NOT_FOUND));
    }
}
