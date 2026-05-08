package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Category;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.repository.CategoryRepository;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.ShopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private com.ecommerce.onlineshopping.repository.OrderRepository orderRepository;

    @Autowired
    private ShopService shopService;

    // --- Admin Analytics ---

    public Result<List<Map<String, Object>>> getGlobalCategoryPreference() {
        List<Product> allProducts = productRepository.findAll();
        Map<Long, Map<String, Integer>> categoryStats = new HashMap<>();

        for (Product p : allProducts) {
            Long catId = p.getCategoryId();
            if (catId == null) continue;

            categoryStats.putIfAbsent(catId, new HashMap<>());
            Map<String, Integer> stats = categoryStats.get(catId);
            
            stats.put("sales", stats.getOrDefault("sales", 0) + (p.getSalesCount() == null ? 0 : p.getSalesCount()));
            stats.put("views", stats.getOrDefault("views", 0) + (p.getViewCount() == null ? 0 : p.getViewCount()));
        }

        // Fetch all categories at once to avoid N+1 query problem
        List<Category> allCategories = categoryRepository.findAll();
        Map<Long, String> categoryNameMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Map<String, Integer>> entry : categoryStats.entrySet()) {
            String categoryName = categoryNameMap.get(entry.getKey());
            if (categoryName != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", categoryName);
                item.put("sales", entry.getValue().get("sales"));
                item.put("views", entry.getValue().get("views"));
                result.add(item);
            }
        }
        return Result.success(result);
    }

    public Result<List<Product>> getGlobalTopProducts() {
        return Result.success(productRepository.findTop10ByStatusOrderBySalesCountDesc(1));
    }

    public Result<Map<String, List<Object>>> getGlobalTrend() {
        Map<String, List<Object>> data = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> sales = new ArrayList<>(); // Using order count for sales volume
        List<Double> amounts = new ArrayList<>(); // Adding total amount

        // Get data for the last 7 days
        java.time.LocalDateTime startDate = java.time.LocalDateTime.now().minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0);
        List<Map<String, Object>> trendData = orderRepository.getGlobalTrendData(startDate);
        
        // Map data by date string for easy lookup
        Map<String, Map<String, Object>> dataMap = new HashMap<>();
        for (Map<String, Object> row : trendData) {
            String dateStr = row.get("date").toString();
            dataMap.put(dateStr, row);
        }

        // Generate exactly 7 days of data
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 0; i < 7; i++) {
            java.time.LocalDateTime currentDate = startDate.plusDays(i);
            String dateStr = currentDate.format(formatter);
            dates.add(currentDate.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd")));
            
            if (dataMap.containsKey(dateStr)) {
                Map<String, Object> row = dataMap.get(dateStr);
                sales.add(((Number) row.get("orderCount")).intValue());
                amounts.add(((Number) row.get("totalSales")).doubleValue());
            } else {
                sales.add(0);
                amounts.add(0.0);
            }
        }
        
        data.put("dates", new ArrayList<>(dates));
        data.put("sales", new ArrayList<>(sales));
        data.put("views", new ArrayList<>(amounts)); // Using views array for amounts to match frontend structure temporarily
        
        return Result.success(data);
    }

    // --- Merchant Analytics ---

    public Result<List<Map<String, Object>>> getShopCategoryPreference(Long userId) {
        if (userId == null) {
            return Result.error("商家ID不能为空");
        }
        Result<Shop> shopRes = shopService.getShopByMerchant(userId);
        if (shopRes.getCode() != 200) return Result.error("店铺不存在");
        Long shopId = shopRes.getData().getId();

        List<Product> products = productRepository.findByShopId(shopId, PageRequest.of(0, 1000)).getContent();
        Map<Long, Map<String, Integer>> categoryStats = new HashMap<>();

        for (Product p : products) {
            Long catId = p.getCategoryId();
            if (catId == null) continue;

            categoryStats.putIfAbsent(catId, new HashMap<>());
            Map<String, Integer> stats = categoryStats.get(catId);
            
            stats.put("sales", stats.getOrDefault("sales", 0) + (p.getSalesCount() == null ? 0 : p.getSalesCount()));
            stats.put("views", stats.getOrDefault("views", 0) + (p.getViewCount() == null ? 0 : p.getViewCount()));
        }

        // Fetch all categories at once to avoid N+1 query problem
        List<Category> allCategories = categoryRepository.findAllById(categoryStats.keySet());
        Map<Long, String> categoryNameMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Map<String, Integer>> entry : categoryStats.entrySet()) {
            String categoryName = categoryNameMap.get(entry.getKey());
            if (categoryName != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", categoryName);
                item.put("sales", entry.getValue().get("sales"));
                item.put("views", entry.getValue().get("views"));
                result.add(item);
            }
        }
        return Result.success(result);
    }

    public Result<List<Product>> getShopTopProducts(Long userId) {
        if (userId == null) {
            return Result.error("商家ID不能为空");
        }
        Result<Shop> shopRes = shopService.getShopByMerchant(userId);
        if (shopRes.getCode() != 200) return Result.error("店铺不存在");
        Long shopId = shopRes.getData().getId();

        // Manual sort since repository method for filtered top N might not exist
        List<Product> products = productRepository.findByShopId(shopId, PageRequest.of(0, 1000)).getContent();
        List<Product> top5 = products.stream()
                .sorted((p1, p2) -> {
                    int s1 = p1.getSalesCount() == null ? 0 : p1.getSalesCount();
                    int s2 = p2.getSalesCount() == null ? 0 : p2.getSalesCount();
                    return s2 - s1;
                })
                .limit(5)
                .collect(Collectors.toList());
        
        return Result.success(top5);
    }
}