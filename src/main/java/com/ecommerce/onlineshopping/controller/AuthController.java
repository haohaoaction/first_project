package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.dto.LoginRequest;
import com.ecommerce.onlineshopping.dto.RegisterRequest;
import com.ecommerce.onlineshopping.dto.UserInfoResponse;
import com.ecommerce.onlineshopping.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        log.info("Login request: account={}, type={}", request.getAccount(), request.getType());
        return userService.login(request);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody @Valid RegisterRequest request) {
        log.info("Register request: username={}", request.getUsername());
        return userService.register(request);
    }

    @GetMapping("/info")
    public Result<UserInfoResponse> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return userService.getUserInfo(userId);
    }

    @PutMapping("/update")
    public Result<UserInfoResponse> updateUserInfo(HttpServletRequest request, @RequestBody UserInfoResponse userInfo) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return userService.updateUserInfo(userId, userInfo);
    }

    @PutMapping("/password")
    public Result<String> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return userService.updatePassword(userId, body.get("oldPassword"), body.get("newPassword"));
    }
}
