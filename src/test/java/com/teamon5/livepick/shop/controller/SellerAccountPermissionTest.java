package com.teamon5.livepick.shop.controller;

import com.teamon5.livepick.shop.model.ShopAdminModel;
import com.teamon5.livepick.shop.model.ShopAdminRole;
import com.teamon5.livepick.shop.model.ShopAdminStatus;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.repository.ShopAdminRepository;
import com.teamon5.livepick.shop.repository.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// X-Account-Id 기반 계정 식별과 OWNER / STAFF 권한 구분 (H2, 실제 서비스·저장소 사용)
@SpringBootTest(properties = {
        "shop.outbox.relay.enabled=false",
        "shop.outbox.cleanup.enabled=false",
        "spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SellerAccountPermissionTest {

    private static final String ACCOUNT_ID = "X-Account-Id";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShopAdminRepository shopAdminRepository;

    private String shopUuid;
    private String owner;
    private String staff;
    private String removedStaff;
    private String suspendedStaff;
    private String otherShopOwner;

    @BeforeEach
    void setUp() {
        ShopModel shop = saveShop();
        ShopModel otherShop = saveShop();
        shopUuid = shop.getShopUuid();

        owner = newAccount();
        staff = newAccount();
        removedStaff = newAccount();
        suspendedStaff = newAccount();
        otherShopOwner = newAccount();

        shopAdminRepository.save(ShopAdminModel.createOwner(shop.getShopId(), owner));
        shopAdminRepository.save(ShopAdminModel.joinAsStaff(shop.getShopId(), staff));

        ShopAdminModel removed = ShopAdminModel.joinAsStaff(shop.getShopId(), removedStaff);
        removed.remove();
        shopAdminRepository.save(removed);

        shopAdminRepository.save(ShopAdminModel.builder()
                .shopId(shop.getShopId())
                .userUuid(suspendedStaff)
                .adminRole(ShopAdminRole.STAFF)
                .adminStatus(ShopAdminStatus.SUSPENDED)
                .suspendedAt(LocalDateTime.now())
                .build());

        shopAdminRepository.save(ShopAdminModel.createOwner(otherShop.getShopId(), otherShopOwner));
    }

    // [추가 2026-12-11] product-service 호출 형태 (X-User-UUID만 전달)
    @Test
    void X_User_UUID만_보내도_쇼핑몰_조회는_된다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header("X-User-UUID", owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"))
                .andExpect(jsonPath("$.data.data.shopUuid").value(shopUuid));
    }

    @Test
    void X_User_UUID로도_다른_쇼핑몰_주인은_조회할_수_없다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header("X-User-UUID", otherShopOwner))
                .andExpect(status().isForbidden());
    }

    @Test
    void 두_헤더가_다르면_X_Account_Id를_따른다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid)
                        .header(ACCOUNT_ID, otherShopOwner)
                        .header("X-User-UUID", owner))
                .andExpect(status().isForbidden());
    }

    @Test
    void 계정_헤더가_하나도_없으면_기존처럼_401이다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void X_User_UUID만으로는_다른_판매자_API를_쓸_수_없다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/dashboard", shopUuid).header("X-User-UUID", owner))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void OWNER는_쇼핑몰을_조회하고_sellerRole이_OWNER로_내려간다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header(ACCOUNT_ID, owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"))
                .andExpect(jsonPath("$.data.data.shopUuid").value(shopUuid));
    }

    @Test
    void STAFF는_쇼핑몰을_조회하고_sellerRole이_STAFF로_내려간다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header(ACCOUNT_ID, staff))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("STAFF"));
    }

    @Test
    void 다른_쇼핑몰_오너는_403() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header(ACCOUNT_ID, otherShopOwner))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4030"));
    }

    @Test
    void 삭제된_직원은_403() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header(ACCOUNT_ID, removedStaff))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4030"));
    }

    @Test
    void 정지된_직원은_403() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid).header(ACCOUNT_ID, suspendedStaff))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4030"));
    }

    @Test
    void STAFF는_오너_전용_직원목록에_403() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/members", shopUuid).header(ACCOUNT_ID, staff))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SHOP4031"));
    }

    @Test
    void OWNER는_직원목록을_조회한다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}/members", shopUuid).header(ACCOUNT_ID, owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sellerRole").value("OWNER"));
    }

    // [변경 2026-12-10] 아래 4개 테스트의 기존 기대값: 400(COMMON4000, 컨트롤러 필수 헤더 검사)
    // common-auth 접근 규칙(AccessRuleFilter)이 컨트롤러보다 먼저 로그인 여부를 확인해 401(COMMON4010)로 응답
    @Test
    void X_Account_Id가_없으면_401() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shop/{shopUuid}", shopUuid))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"));
    }

    // [수정 2026-12-11] 기존: 예전_X_User_UUID만_보내면_401 (쇼핑몰 조회)
    // 변경: product-service 호환을 위해 이 조회만 X-User-UUID를 받음 → X_User_UUID만_보내도_쇼핑몰_조회는_된다
    @Test
    void 예전_X_User_UUID만_보내면_내_쇼핑몰_목록도_401() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shops").header("X-User-UUID", owner))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"));
    }

    @Test
    void 예전_X_User_UUID만_보내면_구독도_401() throws Exception {
        mockMvc.perform(get("/api/v1/shop/{shopUuid}/subscription", shopUuid).header("X-User-UUID", owner))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON4010"));
    }

    @Test
    void 내부_권한조회는_STAFF를_그대로_STAFF로_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions", shopUuid, staff))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopRole").value("STAFF"));
    }

    @Test
    void 내부_권한조회는_삭제된_직원과_다른_쇼핑몰_계정에_403() throws Exception {
        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions", shopUuid, removedStaff))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/internal/shops/{shopUuid}/admins/{accountId}/permissions", shopUuid, otherShopOwner))
                .andExpect(status().isForbidden());
    }

    private ShopModel saveShop() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return shopRepository.save(ShopModel.create(
                "모노" + suffix, null, "mono-" + suffix, null, null, null, null, null));
    }

    private static String newAccount() {
        return UUID.randomUUID().toString();
    }
}
