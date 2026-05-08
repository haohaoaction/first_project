package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/sms")
public class SmsController {

    // Simple in-memory storage for SMS codes: Phone -> {Code, ExpireTime}
    private static final Map<String, SmsEntry> smsCache = new ConcurrentHashMap<>();

    private static class SmsEntry {
        private String code;
        private LocalDateTime expireTime;
        private LocalDateTime createTime;

        SmsEntry(String code, LocalDateTime expireTime) {
            this.code = code;
            this.expireTime = expireTime;
            this.createTime = LocalDateTime.now();
        }

        public String getCode() {
            return code;
        }

        public LocalDateTime getExpireTime() {
            return expireTime;
        }

        public LocalDateTime getCreateTime() {
            return createTime;
        }
    }

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/send")
    public Result<String> sendSms(@RequestBody Map<String, String> params) {
        try {
            String phone = params.get("phone");
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式错误");
            }

            // Check if phone already registered
            if (userRepository.existsByPhone(phone)) {
                return Result.error("该手机号已被注册，无需重复获取验证码");
            }

            // Check if sent within 60s
            if (smsCache.containsKey(phone)) {
                SmsEntry entry = smsCache.get(phone);
                if (entry.getCreateTime().isAfter(LocalDateTime.now().minusSeconds(60))) {
                    return Result.error("操作过于频繁，请稍后再试");
                }
            }

            // Generate 6 digit code (Fixed for testing)
            String code = "123456";
            // String code = String.format("%06d", new Random().nextInt(1000000));
            
            smsCache.put(phone, new SmsEntry(code, LocalDateTime.now().plusMinutes(5)));

            // Mock send
            System.out.println("========== MOCK SMS SEND ==========");
            System.out.println("Phone: " + phone);
            System.out.println("Code: " + code);
            System.out.println("===================================");

            return Result.success("验证码发送成功，5分钟内有效", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    public static boolean verifyCode(String phone, String code) {
        SmsEntry entry = smsCache.get(phone);
        if (entry == null) {
            return false;
        }
        if (entry.getExpireTime().isBefore(LocalDateTime.now())) {
            smsCache.remove(phone);
            return false;
        }
        boolean isValid = entry.getCode().equals(code);
        if (isValid) {
            smsCache.remove(phone);
        }
        return isValid;
    }
}
