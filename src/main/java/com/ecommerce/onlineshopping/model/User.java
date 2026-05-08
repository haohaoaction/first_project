package com.ecommerce.onlineshopping.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username; // Optional, can be auto-generated or same as phone/email if not provided

    @Column(nullable = false)
    private String password; // Encrypted

    @Column(unique = true)
    private String phone;

    @Column(unique = true)
    private String email;

    private String nickname;

    private String avatar;

    @Builder.Default
    private Integer gender = 2; // 0: Female, 1: Male, 2: Secret

    @Builder.Default
    @Column(nullable = false)
    private Integer status = 1; // 1: Active, 0: Disabled

    @Builder.Default
    @Column(name = "role", nullable = false)
    private String role = "USER"; // USER, MERCHANT, ADMIN

    @Builder.Default
    @Column(name = "login_type", nullable = false)
    private String loginType = "password"; // password, sms, oauth

    @Builder.Default
    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Builder.Default
    @Column(name = "language_code")
    private String languageCode = "zh_CN"; // zh_CN, en_US

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
