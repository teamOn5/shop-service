package com.teamon5.livepick.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "shop_category")
// 수정: 등록일을 JPA Auditing으로 자동 입력
@EntityListeners(AuditingEntityListener.class)
@Getter
// 수정: JPA 전용 기본 생성자는 외부에서 사용하지 못하도록 protected로 제한
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@IdClass(ShopCategoryId.class)
public class ShopCategory {

    @Id
    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    // 수정: DB 명세에 맞춰 카테고리 ID를 상품 카테고리 UUID(CHAR(36)) 문자열로 변경
    @Id
    @Column(name = "category_id", nullable = false, length = 36)
    private String categoryId;

    // 수정: 등록 시 등록일 자동 입력
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정: Model에서 Entity로 변환할 때 사용할 Builder 생성자 추가
    @Builder
    private ShopCategory(
            Long shopId,
            String categoryId,
            LocalDateTime createdAt
    ) {
        this.shopId = shopId;
        this.categoryId = categoryId;
        this.createdAt = createdAt;
    }

    // 수정: 등록일은 JPA Auditing이 입력하므로 @PrePersist 제거
}
