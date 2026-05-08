package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.ecommerce.onlineshopping.service.ShopService;
import com.ecommerce.onlineshopping.model.Shop;

@RestController
@RequestMapping("/api/merchant/goods")
public class MerchantController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ShopService shopService;

    private boolean isMerchant(HttpServletRequest request) {
        return "MERCHANT".equals(request.getAttribute("role"));
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> getList(
            HttpServletRequest request,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        // Get Shop ID
        Result<Shop> shopResult = shopService.getShopByMerchant(userId);
        if (shopResult.getCode() != 200) {
             // If no shop, try to create one or return empty
             shopService.createShopForMerchant(userId);
             shopResult = shopService.getShopByMerchant(userId);
             if (shopResult.getCode() != 200) {
                 return Result.error("店铺不存在");
             }
        }
        Shop shopData = shopResult.getData();
        if (shopData == null) {
             return Result.error("店铺数据异常");
        }
        Long shopId = shopData.getId();

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<Product> productPage;
        
        if (name != null && !name.isEmpty() && status != null) {
            productPage = productRepository.findByShopIdAndNameContainingAndStatus(shopId, name, status, pageable);
        } else if (name != null && !name.isEmpty()) {
            productPage = productRepository.findByShopIdAndNameContaining(shopId, name, pageable);
        } else if (status != null) {
            productPage = productRepository.findByShopIdAndStatus(shopId, status, pageable);
        } else {
            productPage = productRepository.findByShopId(shopId, pageable);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", productPage.getContent());
        data.put("total", productPage.getTotalElements());
        data.put("pages", productPage.getTotalPages());
        data.put("current", productPage.getNumber() + 1);

        return Result.success(data);
    }

    @PostMapping("/add")
    public Result<String> addProduct(HttpServletRequest request, @RequestBody Product product) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        if (product.getName() == null || product.getPrice() == null || product.getStock() == null) {
            return Result.error("商品名称、价格、库存必填");
        }
        
        // Auto-fill shop info
        Result<Shop> shopResult = shopService.getShopByMerchant(userId);
        if (shopResult.getCode() != 200) {
            // Try to create shop if missing
            shopService.createShopForMerchant(userId);
            shopResult = shopService.getShopByMerchant(userId);
            if (shopResult.getCode() != 200) {
                 return Result.error("店铺信息获取失败，请联系管理员");
            }
        }
        Shop shopData = shopResult.getData();
        if (shopData == null) {
            return Result.error("店铺数据异常");
        }
        product.setShopId(shopData.getId());
        if (product.getStatus() == null) {
            product.setStatus(1); // Default On Shelf
        }
        
        productRepository.save(product);
        return Result.success("添加成功", null);
    }

    @PutMapping("/update")
    public Result<String> updateProduct(HttpServletRequest request, @RequestBody Product product) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        if (product.getId() == null) {
            return Result.error("商品ID不能为空");
        }

        Optional<Product> existingOpt = productRepository.findById(product.getId());
        if (!existingOpt.isPresent()) {
            return Result.error("商品不存在");
        }
        
        Product existing = existingOpt.get();
        
        // Check ownership via Shop
        Result<Shop> shopResult = shopService.getShopByMerchant(userId);
        Shop shopData = shopResult.getData();
        if (shopResult.getCode() != 200 || shopData == null || existing.getShopId() == null || !existing.getShopId().equals(shopData.getId())) {
            return Result.error("无权操作此商品");
        }

        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        existing.setCategoryId(product.getCategoryId());
        existing.setImageUrl(product.getImageUrl());
        existing.setDetailImages(product.getDetailImages());
        existing.setSpecifications(product.getSpecifications());
        
        // Ensure status is not changed here if not intended, or allow it
        if (product.getStatus() != null) {
             existing.setStatus(product.getStatus());
        }

        productRepository.save(existing);
        return Result.success("更新成功", null);
    }

    @PutMapping("/status/{id}")
    public Result<String> updateStatus(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        Optional<Product> existingOpt = productRepository.findById(id);
        if (!existingOpt.isPresent()) {
            return Result.error("商品不存在");
        }
        
        Product existing = existingOpt.get();
        
        // Check ownership via Shop
        Result<Shop> shopResult = shopService.getShopByMerchant(userId);
        Shop shopData = shopResult.getData();
        if (shopResult.getCode() != 200 || shopData == null || existing.getShopId() == null || !existing.getShopId().equals(shopData.getId())) {
            return Result.error("无权操作此商品");
        }

        // Toggle status
        if (existing.getStatus() == 1) {
            existing.setStatus(0);
        } else {
            existing.setStatus(1);
        }

        productRepository.save(existing);
        return Result.success("状态更新成功", null);
    }
}
