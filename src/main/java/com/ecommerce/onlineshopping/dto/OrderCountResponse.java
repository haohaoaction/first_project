package com.ecommerce.onlineshopping.dto;

import lombok.Data;

@Data
public class OrderCountResponse {
    private Long toPay;    // 待付款
    private Long toShip;   // 待发货
    private Long toReceive; // 待收货
    private Long completed; // 已完成
}
