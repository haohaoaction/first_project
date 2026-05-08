package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.dto.OrderCountResponse;
import com.ecommerce.onlineshopping.model.Order;
import com.ecommerce.onlineshopping.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/counts")
    public Result<OrderCountResponse> getOrderCounts(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return orderService.getOrderCounts(userId);
    }

    @PostMapping("/create")
    public Result<Order> createOrderDirectly(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");

        Object addressIdObj = body.get("addressId");
        Object goodsIdObj = body.get("goodsId");
        Object quantityObj = body.get("quantity");
        
        String currency = (String) body.get("currency");
        Object exchangeRateObj = body.get("exchangeRate");

        if (addressIdObj == null || goodsIdObj == null || quantityObj == null) {
            return Result.error("参数不完整");
        }

        try {
            Long addressId = Long.valueOf(addressIdObj.toString());
            Long goodsId = Long.valueOf(goodsIdObj.toString());
            Integer quantity = Integer.valueOf(quantityObj.toString());
            
            java.math.BigDecimal exchangeRate = null;
            if (exchangeRateObj != null) {
                exchangeRate = new java.math.BigDecimal(exchangeRateObj.toString());
            }
            
            return orderService.createOrderDirectly(userId, addressId, goodsId, quantity, currency, exchangeRate);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误");
        }
    }

    @PostMapping
    public Result<List<Order>> createOrder(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        
        Object addressIdObj = body.get("addressId");
        String currency = (String) body.get("currency");
        Object exchangeRateObj = body.get("exchangeRate");
        
        if (addressIdObj == null) {
            return Result.error("请选择收货地址");
        }
        
        try {
            Long addressId = Long.valueOf(addressIdObj.toString());
            java.math.BigDecimal exchangeRate = null;
            if (exchangeRateObj != null) {
                exchangeRate = new java.math.BigDecimal(exchangeRateObj.toString());
            }
            return orderService.createOrder(userId, addressId, currency, exchangeRate);
        } catch (NumberFormatException e) {
            return Result.error("地址ID格式错误");
        }
    }

    @GetMapping
    public Result<?> getOrderList(HttpServletRequest request,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");

        // If page and size are provided, use paginated version
        if (page > 0 && size > 0) {
            return orderService.getOrderListWithPage(userId, page, size);
        }
        return orderService.getOrderList(userId);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return orderService.getOrderDetail(userId, id);
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return orderService.updateOrderStatus(userId, id, body.get("status"));
    }
}
