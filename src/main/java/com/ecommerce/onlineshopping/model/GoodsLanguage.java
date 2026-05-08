package com.ecommerce.onlineshopping.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "goods_language", indexes = {
    @Index(name = "idx_goods_lang_goods", columnList = "goods_id"),
    @Index(name = "idx_goods_lang_type", columnList = "language_type"),
    @Index(name = "idx_goods_lang_goods_type", columnList = "goods_id, language_type", unique = true)
})
public class GoodsLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "goods_id")
    private Long goodsId;

    @Column(name = "language_type")
    private String languageType;

    private String name;
    private String description;
    
    @Column(name = "spec")
    private String specifications;
}