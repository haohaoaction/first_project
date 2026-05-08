package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Cart;
import com.ecommerce.onlineshopping.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public Result<List<Cart>> getCartList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return cartService.getCartList(userId);
    }

    @PostMapping("/add")
    public Result<String> addToCart(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        
        Object productIdObj = body.get("productId");
        Object quantityObj = body.get("quantity");
        
        if (productIdObj == null || quantityObj == null) {
            return Result.error("参数缺失");
        }
        
        try {
            Long productId = Long.valueOf(productIdObj.toString());
            Integer quantity = Integer.valueOf(quantityObj.toString());
            return cartService.addToCart(userId, productId, quantity);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误");
        }
    }

    @PutMapping("/{id}")
    public Result<String> updateQuantity(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return cartService.updateQuantity(userId, id, body.get("quantity"));
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteCartItem(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return cartService.deleteCartItem(userId, id);
    }

    @PostMapping("/batchDelete")
    public Result<String> batchDeleteCartItems(HttpServletRequest request, @RequestBody Map<String, List<Long>> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        List<Long> cartIds = body.get("cartIds");
        return cartService.batchDeleteCartItems(userId, cartIds);
    }
}
