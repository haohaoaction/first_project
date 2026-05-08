package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.UserCollect;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.UserCollectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CollectService {

    @Autowired
    private UserCollectRepository userCollectRepository;

    @Autowired
    private ProductRepository productRepository;

    public Result<String> addCollect(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            return Result.error("参数不完整");
        }
        
        Optional<UserCollect> existing = userCollectRepository.findByUserIdAndGoodsId(userId, goodsId);
        if (existing.isPresent()) {
            return Result.success("已收藏", null);
        }

        UserCollect collect = new UserCollect();
        collect.setUserId(userId);
        collect.setGoodsId(goodsId);
        userCollectRepository.save(collect);
        
        return Result.success("收藏成功", null);
    }

    @Transactional
    public Result<String> deleteCollect(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            return Result.error("参数不完整");
        }
        
        userCollectRepository.deleteByUserIdAndGoodsId(userId, goodsId);
        return Result.success("取消收藏成功", null);
    }

    public Result<Boolean> checkCollect(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            return Result.success(false);
        }
        return Result.success(userCollectRepository.findByUserIdAndGoodsId(userId, goodsId).isPresent());
    }

    public Result<List<Product>> getCollectList(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        
        List<UserCollect> collects = userCollectRepository.findByUserIdOrderByCreateTimeDesc(userId);
        List<Product> products = new ArrayList<>();
        
        for (UserCollect collect : collects) {
            Long goodsId = collect.getGoodsId();
            if (goodsId != null) {
                Optional<Product> productOpt = productRepository.findById(goodsId);
                productOpt.ifPresent(products::add);
            }
        }
        
        return Result.success(products);
    }
}
