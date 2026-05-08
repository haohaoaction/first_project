package com.ecommerce.onlineshopping.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "goods_info", indexes = {
    @Index(name = "idx_product_category", columnList = "category_id"),
    @Index(name = "idx_product_shop", columnList = "shop_id"),
    @Index(name = "idx_product_status", columnList = "status"),
    @Index(name = "idx_product_sales", columnList = "sales_count"),
    @Index(name = "idx_product_status_sales", columnList = "status, sales_count")
})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "image_url")
    private String imageUrl; // Main image

    @Column(name = "detail_images", length = 2000)
    private String detailImages; // Comma separated URLs

    @Column(name = "specifications", columnDefinition = "TEXT")
    private String specifications; // JSON string for specs

    @Builder.Default
    @Column(name = "sales_count")
    private Integer salesCount = 0;

    @Builder.Default
    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Builder.Default
    @Column(name = "status")
    private Integer status = 1; // 1: On Sale, 0: Off Shelf

    @Column(name = "shop_id")
    private Long shopId;

    @Transient
    private String shopName;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
