package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.ShopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Collections;

import com.ecommerce.onlineshopping.model.GoodsLanguage;
import com.ecommerce.onlineshopping.repository.GoodsLanguageRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private GoodsLanguageRepository goodsLanguageRepository;

    @Autowired
    private ShopRepository shopRepository;

    @javax.persistence.PersistenceContext
    private javax.persistence.EntityManager entityManager;

    // Helper to apply language override for a single product
    private void applyLanguage(Product product, String lang) {
        if (lang == null || product == null || "zh-CN".equalsIgnoreCase(lang)) return;
        applyLanguageBatch(Collections.singletonList(product), lang);
    }

    // Batch apply language to avoid N+1 queries
    private void applyLanguageBatch(List<Product> products, String lang) {
        if (lang == null || products == null || products.isEmpty() || "zh-CN".equalsIgnoreCase(lang)) return;

        List<Long> productIds = products.stream()
                .map(Product::getId)
                .collect(Collectors.toList());

        // Detach to prevent DB update
        products.forEach(entityManager::detach);

        // Batch fetch translations
        List<GoodsLanguage> langList = goodsLanguageRepository.findByGoodsIdInAndLanguageType(productIds, lang);

        // If requested lang is not en-US and some products don't have translation, fallback to en-US
        if (!"en-US".equalsIgnoreCase(lang)) {
            Set<Long> translatedIds = langList.stream()
                    .map(GoodsLanguage::getGoodsId)
                    .collect(Collectors.toSet());

            List<Long> missingIds = productIds.stream()
                    .filter(id -> !translatedIds.contains(id))
                    .collect(Collectors.toList());

            if (!missingIds.isEmpty()) {
                List<GoodsLanguage> fallbackList = goodsLanguageRepository.findByGoodsIdInAndLanguageType(missingIds, "en-US");
                langList.addAll(fallbackList);
            }
        }

        // Build map for quick lookup
        Map<Long, GoodsLanguage> langMap = langList.stream()
                .collect(Collectors.toMap(GoodsLanguage::getGoodsId, l -> l, (a, b) -> a));

        // Apply translations
        for (Product product : products) {
            GoodsLanguage langObj = langMap.get(product.getId());
            if (langObj != null) {
                if (langObj.getName() != null) product.setName(langObj.getName());
                if (langObj.getDescription() != null) product.setDescription(langObj.getDescription());
                if (langObj.getSpecifications() != null) product.setSpecifications(langObj.getSpecifications());
            }
        }
    }

    public Result<Map<String, Object>> getProductList(Long categoryId, String keyword, int page, int size, String sort, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, Long shopId) {
        return getProductList(categoryId, keyword, page, size, sort, minPrice, maxPrice, shopId, null);
    }

    public Result<Map<String, Object>> getProductList(Long categoryId, String keyword, int page, int size, String sort, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, Long shopId, String lang) {
        // Default sort by sales count desc
        Sort sortObj = Sort.by(Sort.Direction.DESC, "salesCount");
        if ("price_asc".equals(sort)) {
            sortObj = Sort.by(Sort.Direction.ASC, "price");
        } else if ("price_desc".equals(sort)) {
            sortObj = Sort.by(Sort.Direction.DESC, "price");
        } else if ("new".equals(sort)) {
            sortObj = Sort.by(Sort.Direction.DESC, "createdAt");
        }

        Pageable pageable = PageRequest.of(page - 1, size, sortObj);
        
        Page<Product> productPage = productRepository.findFiltered(categoryId, keyword, minPrice, maxPrice, shopId, pageable);

        populateShopNames(productPage.getContent());

        // Batch apply language to avoid N+1
        applyLanguageBatch(productPage.getContent(), lang);

        Map<String, Object> data = new HashMap<>();
        data.put("list", productPage.getContent());
        data.put("total", productPage.getTotalElements());
        data.put("pages", productPage.getTotalPages());
        data.put("current", productPage.getNumber() + 1);

        return Result.success(data);
    }

    public Result<Product> getProductDetail(Long id) {
        return getProductDetail(id, null);
    }

    public Result<Product> getProductDetail(Long id, String lang) {
        if (id == null) {
            return Result.error("ID不能为空");
        }
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            // Increment view count
            product.setViewCount(product.getViewCount() == null ? 1 : product.getViewCount() + 1);
             productRepository.save(product);
             
             populateShopNames(java.util.Collections.singletonList(product));
             applyLanguage(product, lang);
             return Result.success(product);
         }
        return Result.error("商品不存在");
    }

    // Recommendation Scheme 1: Hot Products (Sales + Views)
    public Result<List<Product>> getHotRecommendations(int limit, String lang) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> list = productRepository.findRecommendedByHot(pageable);
        populateShopNames(list);
        applyLanguageBatch(list, lang);
        return Result.success(list);
    }

    // Recommendation Scheme 2: ItemCF (Customers also bought)
    public Result<List<Product>> getItemCFRecommendations(Long productId, int limit, String lang) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> list = productRepository.findRecommendedByItemCF(productId, pageable);
        // Fallback: if no correlation data (e.g. new product), show hot products
        if (list == null || list.isEmpty()) {
            list = productRepository.findRecommendedByHot(pageable);
        }
        populateShopNames(list);
        applyLanguageBatch(list, lang);
        return Result.success(list);
    }

    public Result<List<Product>> getTopSelling() {
        List<Product> products = productRepository.findTop10ByStatusOrderBySalesCountDesc(1);
        populateShopNames(products);
        return Result.success(products);
    }

    // For Admin/Test
    public Product saveProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        return productRepository.save(product);
    }

    private void populateShopNames(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        Set<Long> shopIds = products.stream()
                .map(Product::getShopId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        if (shopIds.isEmpty()) {
            return;
        }

        List<Shop> shops = shopRepository.findAllById(shopIds);
        Map<Long, String> shopNameMap = shops.stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getShopName));
        
        for (Product p : products) {
            if (p.getShopId() != null) {
                p.setShopName(shopNameMap.get(p.getShopId()));
            }
        }
    }
}
