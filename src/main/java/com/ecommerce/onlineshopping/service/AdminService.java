package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Order;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.repository.OrderRepository;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.ecommerce.onlineshopping.model.User;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ShopService shopService;

    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userRepository.count());
        stats.put("productCount", productRepository.count());
        stats.put("orderCount", orderRepository.count());
        
        // Calculate total sales
        List<Order> orders = orderRepository.findAll();
        BigDecimal totalSales = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSales", totalSales);

        return Result.success(stats);
    }

    public Result<List<User>> getAllMerchants() {
        return Result.success(userRepository.findByRole("MERCHANT"));
    }

    public Result<String> auditMerchant(Long userId, Integer status) {
        if (userId == null || status == null) {
            return Result.error("参数不完整");
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        if (!"MERCHANT".equals(user.getRole())) {
            return Result.error("该用户不是商家");
        }
        
        user.setStatus(status); // 1: Active, 2: Rejected
        userRepository.save(user);

        if (status == 1) {
            shopService.createShopForMerchant(userId);
        }
        
        return Result.success("审核操作成功", null);
    }

    public Result<List<User>> getAllUsers() {
        return Result.success(userRepository.findByRole("USER"));
    }

    public Result<String> updateUserStatus(Long userId, Integer status) {
        if (userId == null || status == null) {
            return Result.error("参数不完整");
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        if (!"USER".equals(user.getRole())) {
            return Result.error("该用户不是买家");
        }

        user.setStatus(status); // 0: Disabled, 1: Active
        userRepository.save(user);

        return Result.success("状态更新成功", null);
    }

    public Result<List<Product>> getAllProducts() {
        return Result.success(productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Result<Product> saveProduct(Product product) {
        if (product == null) {
            return Result.error("产品不能为空");
        }
        return Result.success(productRepository.save(product));
    }

    public Result<String> deleteProduct(Long id) {
        if (id == null) {
            return Result.error("ID不能为空");
        }
        productRepository.deleteById(id);
        return Result.success("删除成功", null);
    }

    public Result<List<Order>> getAllOrders() {
        return Result.success(orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Result<String> shipOrder(Long orderId) {
        if (orderId == null) {
            return Result.error("订单ID不能为空");
        }
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == 1) { // Only paid orders can be shipped
                order.setStatus(2); // Shipped
                orderRepository.save(order);
                return Result.success("发货成功", null);
            } else {
                return Result.error("订单状态不正确，无法发货");
            }
        }
        return Result.error("订单不存在");
    }
}
