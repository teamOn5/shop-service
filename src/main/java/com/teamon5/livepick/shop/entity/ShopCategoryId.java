package com.teamon5.livepick.shop.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Getter
@NoArgsConstructor
public class ShopCategoryId implements Serializable {

    private Long shopId;

    // 수정: DB 명세에 맞춰 카테고리 ID를 상품 카테고리 UUID(CHAR(36)) 문자열로 변경
    private String categoryId;

    // 수정: categoryId 타입 변경에 맞춰 생성자 파라미터 변경
    public ShopCategoryId(Long shopId, String categoryId) {
        this.shopId = shopId;
        this.categoryId = categoryId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ShopCategoryId that = (ShopCategoryId) o;

        return Objects.equals(shopId, that.shopId)
                && Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shopId, categoryId);
    }
}
