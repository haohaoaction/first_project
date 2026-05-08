package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.service.CollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collect")
public class CollectController {

    @Autowired
    private CollectService collectService;

    @PostMapping("/add")
    public Result<String> addCollect(HttpServletRequest request, @RequestBody Map<String, Long> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        
        Long goodsId = body.get("goodsId");
        return collectService.addCollect(userId, goodsId);
    }

    @DeleteMapping("/delete/{goodsId}")
    public Result<String> deleteCollect(HttpServletRequest request, @PathVariable Long goodsId) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        
        return collectService.deleteCollect(userId, goodsId);
    }

    @GetMapping("/check/{goodsId}")
    public Result<Boolean> checkCollect(HttpServletRequest request, @PathVariable Long goodsId) {
        Long userId = (Long) request.getAttribute("userId");
        // Check check is allowed for logged in users, if not logged in return false
        if (userId == null) return Result.success(false);
        
        return collectService.checkCollect(userId, goodsId);
    }

    @GetMapping("/list")
    public Result<List<Product>> getCollectList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        
        return collectService.getCollectList(userId);
    }
}
