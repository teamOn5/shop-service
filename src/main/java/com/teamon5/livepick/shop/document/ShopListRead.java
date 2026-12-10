package com.teamon5.livepick.shop.document;

import com.teamon5.livepick.shop.model.ShopListReadModel;
import com.teamon5.livepick.shop.model.ShopStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

// 쇼핑몰 목록 조회용 Read Model (MySQL shop_list_read 기준, 쇼핑몰 1개 = 문서 1개)
// 수정(2026-12-10): 팀 Mongo 규칙에 맞춰 컬렉션 이름 shop_list_read → shop_reads (DB는 dev live_stream_db / prod livepick_prod 공유, live는 live_reads)
@Document(collection = ShopListRead.COLLECTION)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopListRead {

    // Shop Read DB 컬렉션 이름 (live-service의 live_reads와 분리)
    public static final String COLLECTION = "shop_reads";

    // shop_list_read의 기본 키인 shop_id를 문서 ID로 사용해 같은 쇼핑몰은 덮어쓰기
    @Id
    private Long shopId;

    @Field("shop_uuid")
    private String shopUuid;

    @Field("shop_name")
    private String shopName;

    @Field("shop_description")
    private String shopDescription;

    @Field("shop_status")
    private ShopStatus shopStatus;

    // 수정: 임시 URL은 만료되므로 저장하지 않고 S3 objectKey만 저장 (조회할 때 임시 URL 발급)
    @Field("logo_key")
    private String logoKey;

    @Field("banner_key")
    private String bannerKey;

    @Field("category_list")
    private List<String> categoryList;

    @Field("product_count")
    private Long productCount;

    @Field("like_count")
    private Long likeCount;

    @Field("subscriber_count")
    private Long subscriberCount;

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Builder
    private ShopListRead(
            Long shopId,
            String shopUuid,
            String shopName,
            String shopDescription,
            ShopStatus shopStatus,
            String logoKey,
            String bannerKey,
            List<String> categoryList,
            Long productCount,
            Long likeCount,
            Long subscriberCount,
            LocalDateTime updatedAt
    ) {
        this.shopId = shopId;
        this.shopUuid = shopUuid;
        this.shopName = shopName;
        this.shopDescription = shopDescription;
        this.shopStatus = shopStatus;
        this.logoKey = logoKey;
        this.bannerKey = bannerKey;
        this.categoryList = categoryList;
        this.productCount = productCount;
        this.likeCount = likeCount;
        this.subscriberCount = subscriberCount;
        this.updatedAt = updatedAt;
    }

    public static ShopListRead from(ShopListReadModel shopListReadModel) {
        return ShopListRead.builder()
                .shopId(shopListReadModel.getShopId())
                .shopUuid(shopListReadModel.getShopUuid())
                .shopName(shopListReadModel.getShopName())
                .shopDescription(shopListReadModel.getShopDescription())
                .shopStatus(shopListReadModel.getShopStatus())
                .logoKey(shopListReadModel.getLogoKey())
                .bannerKey(shopListReadModel.getBannerKey())
                .categoryList(shopListReadModel.getCategoryList())
                .productCount(shopListReadModel.getProductCount())
                .likeCount(shopListReadModel.getLikeCount())
                .subscriberCount(shopListReadModel.getSubscriberCount())
                .updatedAt(shopListReadModel.getUpdatedAt())
                .build();
    }

    public ShopListReadModel toModel() {
        return ShopListReadModel.builder()
                .shopId(shopId)
                .shopUuid(shopUuid)
                .shopName(shopName)
                .shopDescription(shopDescription)
                .shopStatus(shopStatus)
                .logoKey(logoKey)
                .bannerKey(bannerKey)
                .categoryList(categoryList)
                .productCount(productCount)
                .likeCount(likeCount)
                .subscriberCount(subscriberCount)
                .updatedAt(updatedAt)
                .build();
    }
}
