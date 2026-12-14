package com.teamon5.livepick.shop.repository;

import com.teamon5.livepick.shop.entity.ShopNotice;
import com.teamon5.livepick.shop.model.ShopNoticeModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShopNoticeRepositoryImpl implements ShopNoticeRepository {

    private final ShopNoticeJpaRepository shopNoticeJpaRepository;

    // 공지 UUID로 조회
    @Override
    public Optional<ShopNoticeModel> findByNoticeUuid(String noticeUuid) {
        return shopNoticeJpaRepository.findByNoticeUuid(noticeUuid)
                .map(ShopNotice::toModel);
    }

    // 수정: 수정·삭제 작업용으로 공지 행을 잠그고 조회
    @Override
    public Optional<ShopNoticeModel> findByNoticeUuidForUpdate(String noticeUuid) {
        return shopNoticeJpaRepository.findByNoticeUuidForUpdate(noticeUuid)
                .map(ShopNotice::toModel);
    }

    // 쇼핑몰 공지 목록 조회 (삭제된 공지 제외, 상단 고정 우선 후 최신 게시순)
    @Override
    public List<ShopNoticeModel> findAllByShopId(Long shopId, int page, int size) {
        // 고정 여부와 게시일이 같을 때도 페이지 간 순서가 바뀌지 않도록 공지 ID를 마지막 정렬 기준으로 추가
        Sort sort = Sort.by(
                Sort.Order.desc("isPinned"),
                Sort.Order.desc("publishedAt"),
                Sort.Order.desc("noticeId")
        );
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return shopNoticeJpaRepository.findAllByShopIdAndDeletedAtIsNull(shopId, pageRequest)
                .stream()
                .map(ShopNotice::toModel)
                .toList();
    }

    // 수정: 대시보드용 최근 공지 조회 (삭제된 공지 제외, 상단 고정 여부와 관계없이 최신 게시순)
    @Override
    public List<ShopNoticeModel> findRecentByShopId(Long shopId, int size) {
        Sort sort = Sort.by(
                Sort.Order.desc("publishedAt"),
                Sort.Order.desc("noticeId")
        );
        PageRequest pageRequest = PageRequest.of(0, size, sort);

        return shopNoticeJpaRepository.findAllByShopIdAndDeletedAtIsNull(shopId, pageRequest)
                .stream()
                .map(ShopNotice::toModel)
                .toList();
    }

    // 쇼핑몰 공지 전체 개수 조회 (삭제된 공지 제외)
    @Override
    public long countByShopId(Long shopId) {
        return shopNoticeJpaRepository.countByShopIdAndDeletedAtIsNull(shopId);
    }

    // 공지 저장
    @Override
    public ShopNoticeModel save(ShopNoticeModel noticeModel) {
        ShopNotice savedNotice = shopNoticeJpaRepository.save(ShopNotice.from(noticeModel));

        return savedNotice.toModel();
    }
}