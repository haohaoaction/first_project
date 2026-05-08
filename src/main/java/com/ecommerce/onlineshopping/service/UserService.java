package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.dto.LoginRequest;
import com.ecommerce.onlineshopping.dto.RegisterRequest;
import com.ecommerce.onlineshopping.dto.UserInfoResponse;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.UserRepository;
import com.ecommerce.onlineshopping.util.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Fixed SMS code for demo
    private static final String FIXED_SMS_CODE = "888888";

    public Result<Map<String, Object>> login(LoginRequest request) {
        String type = request.getType();
        User user = null;

        if ("password".equalsIgnoreCase(type)) {
            // Login with Password
            // Account can be username, email or phone
            String account = request.getAccount();
            String password = request.getPassword();
            
            if (account == null || password == null) {
                return Result.error("账号或密码不能为空");
            }

            // Try to find by username, email, or phone based on format
            Optional<User> userOpt;
            if (account.contains("@")) {
                userOpt = userRepository.findByEmail(account);
            } else if (account.matches("^1[3-9]\\d{9}$")) {
                userOpt = userRepository.findByPhone(account);
            } else {
                userOpt = userRepository.findByUsername(account);
            }

            if (!userOpt.isPresent()) {
                return Result.error("用户不存在或账号错误");
            }

            user = userOpt.get();
            // Verify password (BCrypt)
            if (password == null || user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
                return Result.error("密码错误");
            }

        } else if ("sms".equalsIgnoreCase(type)) {
            // Login with SMS Code
            String phone = request.getPhone();
            String code = request.getCode();

            if (phone == null || code == null) {
                return Result.error("手机号或验证码不能为空");
            }

            if (!FIXED_SMS_CODE.equals(code)) {
                return Result.error("验证码错误");
            }

            Optional<User> userOpt = userRepository.findByPhone(phone);
            if (!userOpt.isPresent()) {
                return Result.error("手机号未注册");
            }
            user = userOpt.get();
        } else {
            return Result.error("不支持的登录方式");
        }

        if (user.getStatus() != null && user.getStatus() != 1) {
            if (user.getStatus() == 0) {
                return Result.error("账号待审核或已被禁用");
            } else if (user.getStatus() == 2) {
                return Result.error("账号已被封禁");
            }
            return Result.error("账号状态异常");
        }

        // Generate Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", convertToUserInfo(user));
        
        return Result.success("登录成功", data);
    }



    public Result<String> register(RegisterRequest request) {
        if (request.getPassword() == null) {
            return Result.error("密码不能为空");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }
        if (request.getEmail() != null && !request.getEmail().isEmpty() && userRepository.existsByEmail(request.getEmail())) {
            return Result.error("邮箱已存在");
        }
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            if (userRepository.existsByPhone(request.getPhone())) {
                return Result.error("手机号已存在");
            }
        } else {
             return Result.error("手机号不能为空");
        }

        User user = new User();
        BeanUtils.copyProperties(request, user);
        
        // Handle empty strings for unique fields to avoid constraint violations
        if (user.getEmail() != null && user.getEmail().isEmpty()) {
            user.setEmail(null);
        }
        
        // Encrypt password (BCrypt)
        if (request.getPassword() != null) {
            String encryptedPassword = passwordEncoder.encode(request.getPassword());
            user.setPassword(encryptedPassword);
        }
        
        // Role handling
        if ("MERCHANT".equalsIgnoreCase(request.getRole())) {
            user.setRole("MERCHANT");
            user.setStatus(0); // Merchant needs audit
        } else {
            user.setRole("USER");
            user.setStatus(1); // User is active by default
        }
        
        if (user.getNickname() == null) {
            user.setNickname(user.getUsername());
        }

        userRepository.save(user);
        return Result.success("注册成功", null);
    }

    public Result<UserInfoResponse> getUserInfo(Long userId) {
        if (userId == null) {
            return Result.error("ID不能为空");
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        return Result.success(convertToUserInfo(user));
    }

    @SuppressWarnings("null")
    public Result<UserInfoResponse> updateUserInfo(Long userId, UserInfoResponse userInfo) {
        if (userId == null) {
            return Result.error("ID不能为空");
        }
        if (userInfo == null) {
            return Result.error("参数不完整");
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();
        
        if (userInfo.getNickname() != null) user.setNickname(userInfo.getNickname());
        if (userInfo.getEmail() != null) user.setEmail(userInfo.getEmail());
        if (userInfo.getPhone() != null) user.setPhone(userInfo.getPhone());
        if (userInfo.getAvatar() != null) user.setAvatar(userInfo.getAvatar());
        if (userInfo.getGender() != null) user.setGender(userInfo.getGender());
        
        userRepository.save(user);
        return Result.success(convertToUserInfo(user));
    }

    @SuppressWarnings("null")
    public Result<String> updatePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            return Result.error("ID不能为空");
        }
        if (oldPassword == null || newPassword == null) {
            return Result.error("密码不能为空");
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOpt.get();

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        return Result.success("修改成功", null);
    }

    private UserInfoResponse convertToUserInfo(User user) {
        if (user == null) {
            return null;
        }
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }
}
