package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/merchant/shop")
public class MerchantShopController {

    @Autowired
    private ShopService shopService;private Long getCurrentUserId(HttpServletRequest request) { return (Long) request.getAttribute("userId"); }

    private boolean isMerchant(HttpServletRequest request) { return "MERCHANT".equals(request.getAttribute("role")); }

    @GetMapping("/info")
    public Result<Shop> getInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");
        
        // Ensure shop exists
        shopService.createShopForMerchant(userId);
        
        return shopService.getShopByMerchant(userId);
    }

    @PutMapping("/update")
    public Result<String> updateInfo(HttpServletRequest request, @RequestBody Map<String, String> body) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        String shopName = body.get("shopName");
        String shopLogo = body.get("shopLogo");
        
        return shopService.updateShopInfo(userId, shopName, shopLogo);
    }
}
