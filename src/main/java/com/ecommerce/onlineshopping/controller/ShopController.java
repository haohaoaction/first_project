package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    @Autowired
    private ShopService shopService;

    @GetMapping("/{id}")
    public Result<Shop> getShopDetail(@PathVariable Long id) {
        Result<Shop> result = shopService.getShopById(id);
        if (result.getCode() == 200) {
            Shop shop = result.getData();
            if (shop.getStatus() != 1) {
                return Result.error("店铺已被封禁或不存在");
            }
        }
        return result;
    }
}
