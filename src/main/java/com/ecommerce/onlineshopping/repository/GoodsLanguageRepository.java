package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.GoodsLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GoodsLanguageRepository extends JpaRepository<GoodsLanguage, Long> {
    Optional<GoodsLanguage> findByGoodsIdAndLanguageType(Long goodsId, String languageType);

    // Find all translations for multiple goods and a specific language
    List<GoodsLanguage> findByGoodsIdInAndLanguageType(List<Long> goodsIds, String languageType);
}