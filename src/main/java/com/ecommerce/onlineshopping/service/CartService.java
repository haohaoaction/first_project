package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Cart;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.repository.CartRepository;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    public Result<List<Cart>> getCartList(Long userId) {
        if (userId == null) {
             return Result.error("用户ID不能为空");
        }
        List<Cart> carts = cartRepository.findByUserId(userId);

        // Batch fetch products to avoid N+1
        List<Long> productIds = carts.stream()
                .map(Cart::getProductId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        if (!productIds.isEmpty()) {
            Map<Long, Product> productMap = productRepository.findByIdIn(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
            carts.forEach(cart -> {
                if (cart.getProductId() != null) {
                    cart.setProduct(productMap.get(cart.getProductId()));
                }
            });
        }

        return Result.success(carts);
    }

    public Result<String> addToCart(Long userId, Long productId, Integer quantity) {
        if (userId == null || productId == null || quantity == null) {
             return Result.error("参数不完整");
        }
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            return Result.error("商品不存在");
        }
        
        Optional<Cart> existingCart = cartRepository.findByUserIdAndProductId(userId, productId);
        if (existingCart.isPresent()) {
            Cart cart = existingCart.get();
            cart.setQuantity(cart.getQuantity() + quantity);
            cartRepository.save(cart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
        return Result.success("加入购物车成功", null);
    }

    public Result<String> updateQuantity(Long userId, Long cartId, Integer quantity) {
        if (userId == null || cartId == null || quantity == null) {
             return Result.error("参数不完整");
        }
        Optional<Cart> cartOpt = cartRepository.findById(cartId);
        if (!cartOpt.isPresent()) {
            return Result.error("购物车记录不存在");
        }
        Cart cart = cartOpt.get();
        if (!cart.getUserId().equals(userId)) {
            return Result.error("无权操作");
        }
        
        if (quantity <= 0) {
            cartRepository.delete(cart);
        } else {
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
        return Result.success("更新成功", null);
    }

    public Result<String> deleteCartItem(Long userId, Long cartId) {
        if (userId == null || cartId == null) {
             return Result.error("参数不完整");
        }
        Optional<Cart> cartOpt = cartRepository.findById(cartId);
        if (cartOpt.isPresent()) {
            if (cartOpt.get().getUserId().equals(userId)) {
                cartRepository.deleteById(cartId);
            } else {
                return Result.error("无权操作");
            }
        }
        return Result.success("删除成功", null);
    }

    @Transactional
    public Result<String> batchDeleteCartItems(Long userId, List<Long> cartIds) {
        if (userId == null || cartIds == null || cartIds.isEmpty()) {
            return Result.error("参数不完整");
        }
        for (Long cartId : cartIds) {
            if (cartId == null) continue;
            Optional<Cart> cartOpt = cartRepository.findById(cartId);
            if (cartOpt.isPresent() && cartOpt.get().getUserId().equals(userId)) {
                cartRepository.deleteById(cartId);
            }
        }
        return Result.success("批量删除成功", null);
    }
}
