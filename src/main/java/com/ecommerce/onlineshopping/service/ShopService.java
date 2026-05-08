package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.ShopRepository;
import com.ecommerce.onlineshopping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ShopService {

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void createShopForMerchant(Long merchantId) {
        if (merchantId == null || shopRepository.existsByMerchantId(merchantId)) {
            return;
        }
        Optional<User> userOpt = userRepository.findById(merchantId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Shop shop = new Shop();
            shop.setMerchantId(merchantId);
            shop.setShopName(user.getUsername() + "的小店");
            shop.setStatus(1); // Active by default if created by system logic
            shopRepository.save(shop);
        }
    }

    public Result<Shop> getShopByMerchant(Long merchantId) {
        if (merchantId == null) return Result.error("商家ID不能为空");
        Optional<Shop> shopOpt = shopRepository.findByMerchantId(merchantId);
        return shopOpt.map(Result::success).orElseGet(() -> Result.error("店铺不存在"));
    }

    public Result<Shop> getShopById(Long id) {
        if (id == null) return Result.error("店铺ID不能为空");
        return shopRepository.findById(id).map(Result::success).orElse(Result.error("店铺不存在"));
    }

    @Transactional
    public Result<String> updateShopInfo(Long merchantId, String shopName, String shopLogo) {
        if (merchantId == null) return Result.error("商家ID不能为空");
        Optional<Shop> shopOpt = shopRepository.findByMerchantId(merchantId);
        if (!shopOpt.isPresent()) {
            return Result.error("店铺不存在");
        }
        Shop shop = shopOpt.get();
        if (shopName != null && !shopName.isEmpty()) {
            shop.setShopName(shopName);
        }
        if (shopLogo != null && !shopLogo.isEmpty()) {
            shop.setShopLogo(shopLogo);
        }
        shopRepository.save(shop);
        return Result.success("更新成功", null);
    }
}
