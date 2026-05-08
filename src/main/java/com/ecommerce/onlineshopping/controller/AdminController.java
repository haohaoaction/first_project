package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Order;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

@GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(HttpServletRequest request) {
        
        return adminService.getDashboardStats();
    }

    @GetMapping("/products")
    public Result<List<Product>> getProducts(HttpServletRequest request) {
        
        return adminService.getAllProducts();
    }

    @PostMapping("/products")
    public Result<Product> createProduct(HttpServletRequest request, @RequestBody Product product) {
        
        return adminService.saveProduct(product);
    }

    @PutMapping("/products/{id}")
    public Result<Product> updateProduct(HttpServletRequest request, @PathVariable Long id, @RequestBody Product product) {
        
        product.setId(id);
        return adminService.saveProduct(product);
    }

    @DeleteMapping("/products/{id}")
    public Result<String> deleteProduct(HttpServletRequest request, @PathVariable Long id) {
        
        return adminService.deleteProduct(id);
    }

    @GetMapping("/orders")
    public Result<List<Order>> getOrders(HttpServletRequest request) {
        
        return adminService.getAllOrders();
    }

    @PutMapping("/orders/{id}/ship")
    public Result<String> shipOrder(HttpServletRequest request, @PathVariable Long id) {
        
        return adminService.shipOrder(id);
    }

    @GetMapping("/merchants")
    public Result<List<User>> getMerchants(HttpServletRequest request) {
        
        return adminService.getAllMerchants();
    }

    @PutMapping("/merchants/{id}/audit")
    public Result<String> auditMerchant(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        
        Integer status = body.get("status");
        return adminService.auditMerchant(id, status);
    }

    @GetMapping("/users")
    public Result<List<User>> getUsers(HttpServletRequest request) {
        
        return adminService.getAllUsers();
    }

    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        
        Integer status = body.get("status");
        return adminService.updateUserStatus(id, status);
    }
}
