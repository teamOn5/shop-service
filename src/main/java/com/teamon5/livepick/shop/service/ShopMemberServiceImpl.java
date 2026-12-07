package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.response.MyShopGroupResponse;
import com.teamon5.livepick.shop.dto.response.MyShopListResponse;
import com.teamon5.livepick.shop.dto.response.MyShopResponse;
import com.teamon5.livepick.shop.dto.response.ShopMemberResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.ShopAdminHistoryModel;
import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopMemberPolicy;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopAdminHistoryRepository;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// 쇼핑몰 구성원(오너, 직원) 관리와 내 쇼핑몰 목록
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopMemberServiceImpl implements ShopMemberService {

    private final ShopFinder shopFinder;
    private final ShopRepository shopRepository;
    private final ShopAdminRepository shopAdminRepository;
    private final ShopAdminHistoryRepository shopAdminHistoryRepository;
    private final ShopMediaService shopMediaService;

    // 쇼핑몰 구성원 목록 (오너가 맨 앞, 나머지는 참여 순서)
    @Override
    public List<ShopMemberResponse> getMembers(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);

        return shopAdminRepository.findAllActiveByShopId(shopModel.getShopId()).stream()
                .sorted(Comparator.comparing((ShopAdminModel admin) -> !admin.isOwner()))
                .map(ShopMemberResponse::from)
                .toList();
    }

    // 직원 삭제
    // 삭제된 직원은 초대코드로 다시 참여할 수 있음 (인원 제한 안에서)
    @Override
    @Transactional
    public void removeMember(String shopUuid, String targetUserUuid, String ownerUserUuid) {
        // 삭제와 참여가 동시에 들어와도 인원 계산이 어긋나지 않도록 쇼핑몰 행을 잠금
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);

        ShopAdminModel targetAdmin = shopAdminRepository
                .findActiveByShopIdAndUserUuid(shopModel.getShopId(), targetUserUuid)
                .orElseThrow(() -> new BusinessException(ShopErrorCode.MEMBER_NOT_FOUND));

        targetAdmin.remove();
        shopAdminRepository.save(targetAdmin);
        shopAdminHistoryRepository.save(
                ShopAdminHistoryModel.removed(shopModel.getShopId(), targetUserUuid, ownerUserUuid));
    }

    // 내 쇼핑몰 목록
    // 승인 대기·정지 쇼핑몰도 포함 (화면에서 상태 배지로 구분), 삭제된 쇼핑몰은 제외
    @Override
    public MyShopListResponse getMyShops(String userUuid) {
        List<ShopAdminModel> myAdmins = shopAdminRepository.findAllActiveByUserUuid(userUuid);
        List<Long> shopIds = myAdmins.stream().map(ShopAdminModel::getShopId).distinct().toList();

        Map<Long, ShopModel> shops = shopRepository.findAllByShopIds(shopIds).stream()
                .filter(shopModel -> !shopModel.isDeleted())
                .collect(Collectors.toMap(ShopModel::getShopId, Function.identity()));
        Map<Long, Long> memberCounts = shopAdminRepository.countActiveByShopIds(shops.keySet());

        List<MyShopResponse> ownedShops = new ArrayList<>();
        List<MyShopResponse> staffShops = new ArrayList<>();

        for (ShopAdminModel admin : myAdmins) {
            ShopModel shopModel = shops.get(admin.getShopId());

            if (shopModel == null) {
                continue;
            }

            MyShopResponse myShop = MyShopResponse.of(
                    admin,
                    shopModel,
                    shopMediaService.getViewUrl(shopModel.getLogoMediaId()),
                    memberCounts.getOrDefault(shopModel.getShopId(), 0L)
            );

            if (admin.isOwner()) {
                ownedShops.add(myShop);
            } else {
                staffShops.add(myShop);
            }
        }

        return new MyShopListResponse(
                MyShopGroupResponse.of(ownedShops, ShopMemberPolicy.MAX_OWNED_SHOPS),
                MyShopGroupResponse.of(staffShops, ShopMemberPolicy.MAX_STAFF_SHOPS),
                ShopMemberPolicy.MAX_MEMBERS_PER_SHOP
        );
    }
}
