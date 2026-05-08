package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;// --- Helpers ---

    private Long getCurrentUserId(HttpServletRequest request) { return (Long) request.getAttribute("userId"); }

private boolean isMerchant(HttpServletRequest request) { return "MERCHANT".equals(request.getAttribute("role")); }

    // --- Admin Endpoints ---

    @GetMapping("/admin/analytics/category-preference")
    public Result<List<Map<String, Object>>> getGlobalCategoryPreference(HttpServletRequest request) {
        
        return analyticsService.getGlobalCategoryPreference();
    }

    @GetMapping("/admin/analytics/top-products")
    public Result<List<Product>> getGlobalTopProducts(HttpServletRequest request) {
        
        return analyticsService.getGlobalTopProducts();
    }

    @GetMapping("/admin/analytics/trend")
    public Result<Map<String, List<Object>>> getGlobalTrend(HttpServletRequest request) {
        
        return analyticsService.getGlobalTrend();
    }

    // --- Merchant Endpoints ---

    @GetMapping("/merchant/analytics/category-preference")
    public Result<List<Map<String, Object>>> getShopCategoryPreference(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (!isMerchant(request)) return Result.error("无权访问");
        return analyticsService.getShopCategoryPreference(userId);
    }

    @GetMapping("/merchant/analytics/top-products")
    public Result<List<Product>> getShopTopProducts(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (!isMerchant(request)) return Result.error("无权访问");
        return analyticsService.getShopTopProducts(userId);
    }
}