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
@Document(collection = "shop_list_read")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopListRead {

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

    @Field("logo_url")
    private String logoUrl;

    @Field("banner_url")
    private String bannerUrl;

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
            String logoUrl,
            String bannerUrl,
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
        this.logoUrl = logoUrl;
        this.bannerUrl = bannerUrl;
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
                .logoUrl(shopListReadModel.getLogoUrl())
                .bannerUrl(shopListReadModel.getBannerUrl())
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
                .logoUrl(logoUrl)
                .bannerUrl(bannerUrl)
                .categoryList(categoryList)
                .productCount(productCount)
                .likeCount(likeCount)
                .subscriberCount(subscriberCount)
                .updatedAt(updatedAt)
                .build();
    }
}
