package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendationController {

    @Autowired
    private ProductService productService;

    // Scheme 1: Hot Products (Based on Sales + Views)
    @GetMapping("/hot")
    public Result<List<Product>> getHotRecommendations(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(value = "lang", required = false) String lang) {
        return productService.getHotRecommendations(limit, lang);
    }

    // Scheme 2: ItemCF (Based on "Users who bought X also bought Y")
    @GetMapping("/item-cf/{productId}")
    public Result<List<Product>> getItemCFRecommendations(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") int limit,
            @RequestParam(value = "lang", required = false) String lang) {
        return productService.getItemCFRecommendations(productId, limit, lang);
    }
}
