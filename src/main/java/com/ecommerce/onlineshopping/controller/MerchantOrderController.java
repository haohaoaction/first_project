package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Order;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/merchant/orders")
public class MerchantOrderController {

    @Autowired
    private OrderService orderService;private Long getCurrentUserId(HttpServletRequest request) { return (Long) request.getAttribute("userId"); }

    private boolean isMerchant(HttpServletRequest request) { return "MERCHANT".equals(request.getAttribute("role")); }

    @GetMapping("/list")
    public Result<?> getList(HttpServletRequest request,
                             @RequestParam(required = false) Integer status,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        if (page > 0 && size > 0) {
            return orderService.getMerchantOrderListWithPage(userId, status, page, size);
        }
        return orderService.getMerchantOrderList(userId, status);
    }

    @PutMapping("/ship/{id}")
    public Result<String> shipOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getCurrentUserId(request);
        if (userId == null) return Result.error("未登录");
        if (!isMerchant(request)) return Result.error("无权限");

        return orderService.shipOrder(userId, id);
    }
}
