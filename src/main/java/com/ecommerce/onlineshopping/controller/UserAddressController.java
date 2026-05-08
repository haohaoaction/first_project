package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.UserAddress;
import com.ecommerce.onlineshopping.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/address")
public class UserAddressController {

    @Autowired
    private UserAddressService userAddressService;

    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return userAddressService.getAddressList(userId);
    }

    @PostMapping("/add")
    public Result<String> addAddress(HttpServletRequest request, @RequestBody UserAddress address) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return userAddressService.addAddress(userId, address);
    }

    @PutMapping("/update")
    public Result<String> updateAddress(HttpServletRequest request, @RequestBody UserAddress address) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return userAddressService.updateAddress(userId, address);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return userAddressService.deleteAddress(userId, id);
    }

    @PutMapping("/setDefault/{id}")
    public Result<String> setDefault(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.error("Unauthorized");
        return userAddressService.setDefault(userId, id);
    }
}
