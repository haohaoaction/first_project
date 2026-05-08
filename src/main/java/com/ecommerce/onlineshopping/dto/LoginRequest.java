package com.ecommerce.onlineshopping.dto;

import lombok.Data;

@Data
public class LoginRequest {
    // Can be username, email, or phone
    private String account;
    
    private String password;
    
    private String phone;
    
    private String code;
    
    // "password" or "sms"
    private String type = "password";
}
