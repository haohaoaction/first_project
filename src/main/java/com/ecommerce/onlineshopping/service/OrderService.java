package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.dto.OrderCountResponse;
import com.ecommerce.onlineshopping.model.Cart;
import com.ecommerce.onlineshopping.model.Order;
import com.ecommerce.onlineshopping.model.OrderItem;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.model.Shop;
import com.ecommerce.onlineshopping.repository.CartRepository;
import com.ecommerce.onlineshopping.repository.CommentRepository;
import com.ecommerce.onlineshopping.repository.OrderRepository;
import com.ecommerce.onlineshopping.repository.ProductRepository;
import com.ecommerce.onlineshopping.repository.ShopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

import com.ecommerce.onlineshopping.model.UserAddress;
import com.ecommerce.onlineshopping.repository.UserAddressRepository;

import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.UserRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private UserAddressRepository userAddressRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Transactional
    public Result<Order> createOrderDirectly(Long userId, Long addressId, Long productId, Integer quantity, String currency, BigDecimal exchangeRate) {
        if (userId == null || addressId == null || productId == null || quantity == null) {
            return Result.error("参数不完整");
        }
        
        // Double check user status
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent() || userOpt.get().getStatus() == null || userOpt.get().getStatus() != 1) {
            return Result.error("账号状态异常，无法下单");
        }
        
        Optional<UserAddress> addressOpt = userAddressRepository.findById(addressId);
        if (!addressOpt.isPresent() || !addressOpt.get().getUserId().equals(userId)) {
            return Result.error("收货地址不存在或无效");
        }
        UserAddress address = addressOpt.get();
        
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            return Result.error("商品不存在");
        }
        Product product = productOpt.get();
        if (product.getStock() < quantity) {
            return Result.error("库存不足，无法购买");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(generateOrderNo());
        order.setStatus(0); // Pending Payment
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(address.getAddress());
        
        // Save currency info
        order.setCurrency(currency != null ? currency : "CNY");
        order.setExchangeRate(exchangeRate != null ? exchangeRate : BigDecimal.ONE);
        
        // Get Merchant ID from Shop
        if (product.getShopId() != null) {
            Long shopId = product.getShopId();
            if (shopId != null) {
                shopRepository.findById(shopId).ifPresent(shop -> order.setMerchantId(shop.getMerchantId()));
            }
        }

        // Deduct stock
        product.setStock(product.getStock() - quantity);
        product.setSalesCount(product.getSalesCount() + quantity);
        productRepository.save(product);

        List<OrderItem> orderItems = new ArrayList<>();
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getImageUrl());
        item.setPrice(product.getPrice());
        item.setQuantity(quantity);
        
        orderItems.add(item);
        
        order.setTotalAmount(product.getPrice().multiply(new BigDecimal(quantity)));
        order.setItems(orderItems);
        
        Order savedOrder = orderRepository.save(order);

        return Result.success("下单成功", savedOrder);
    }

    public Result<OrderCountResponse> getOrderCounts(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        
        OrderCountResponse response = new OrderCountResponse();
        // 0: Pending Payment, 1: To Ship, 2: To Receive, 3: Completed
        response.setToPay(orderRepository.countByUserIdAndStatus(userId, 0));
        response.setToShip(orderRepository.countByUserIdAndStatus(userId, 1));
        response.setToReceive(orderRepository.countByUserIdAndStatus(userId, 2));
        response.setCompleted(orderRepository.countByUserIdAndStatus(userId, 3));
        
        return Result.success(response);
    }

    @Transactional
    public Result<List<Order>> createOrder(Long userId, Long addressId, String currency, BigDecimal exchangeRate) {
        if (userId == null) {
             return Result.error("用户ID不能为空");
        }

        // Double check user status
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent() || userOpt.get().getStatus() == null || userOpt.get().getStatus() != 1) {
            return Result.error("账号状态异常，无法下单");
        }
        if (addressId == null) {
             return Result.error("地址ID不能为空");
        }
        
        Optional<UserAddress> addressOpt = userAddressRepository.findById(addressId);
        if (!addressOpt.isPresent() || !addressOpt.get().getUserId().equals(userId)) {
            return Result.error("收货地址不存在或无效");
        }
        UserAddress address = addressOpt.get();
        
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            return Result.error("购物车为空");
        }

        // Batch fetch products to avoid N+1
        List<Long> productIds = cartItems.stream()
                .map(Cart::getProductId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productRepository.findByIdIn(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // Batch fetch shops to avoid N+1
        Set<Long> shopIds = productMap.values().stream()
                .map(Product::getShopId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Map<Long, Long> shopMerchantMap = new HashMap<>();
        if (!shopIds.isEmpty()) {
            shopRepository.findAllById(shopIds).forEach(shop ->
                shopMerchantMap.put(shop.getId(), shop.getMerchantId())
            );
        }

        // Group by merchantId
        Map<Long, List<Cart>> merchantCartMap = new HashMap<>();
        for (Cart cart : cartItems) {
            Long productId = cart.getProductId();
            if (productId == null) continue;

            Product product = productMap.get(productId);
            if (product != null) {
                Long merchantId = 0L;
                if (product.getShopId() != null) {
                    merchantId = shopMerchantMap.getOrDefault(product.getShopId(), 0L);
                }
                merchantCartMap.computeIfAbsent(merchantId, k -> new ArrayList<>()).add(cart);
            }
        }
        
        List<Order> createdOrders = new ArrayList<>();
        
        for (Map.Entry<Long, List<Cart>> entry : merchantCartMap.entrySet()) {
            Long merchantId = entry.getKey();
            List<Cart> merchantItems = entry.getValue();
            
            Order order = new Order();
            order.setUserId(userId);
            order.setMerchantId(merchantId);
            order.setOrderNo(generateOrderNo());
            order.setStatus(0); // Pending Payment
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getPhone());
            order.setReceiverAddress(address.getAddress());
            
            // Save currency info
            order.setCurrency(currency != null ? currency : "CNY");
            order.setExchangeRate(exchangeRate != null ? exchangeRate : BigDecimal.ONE);

            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();

            for (Cart cart : merchantItems) {
                Product product = productRepository.findById(cart.getProductId()).orElse(null);
                if (product == null) continue;
                
                if (product.getStock() < cart.getQuantity()) {
                    throw new RuntimeException("商品 " + product.getName() + " 库存不足");
                }
                
                // Deduct stock
                product.setStock(product.getStock() - cart.getQuantity());
                product.setSalesCount(product.getSalesCount() + cart.getQuantity());
                productRepository.save(product);

                OrderItem item = new OrderItem();
                item.setOrder(order);
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getImageUrl());
                item.setPrice(product.getPrice());
                item.setQuantity(cart.getQuantity());
                
                orderItems.add(item);
                totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            }

            order.setTotalAmount(totalAmount);
            order.setItems(orderItems);
            
            createdOrders.add(orderRepository.save(order));
        }
        
        // Clear cart
        cartRepository.deleteAll(cartItems);

        return Result.success("下单成功", createdOrders);
    }

    @Transactional(readOnly = true)
    public Result<List<Order>> getOrderList(Long userId) {
        if (userId == null) {
             return Result.error("用户ID不能为空");
        }
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);

        // Batch fetch comments to avoid N+1
        List<Long> allOrderItemIds = orders.stream()
                .filter(order -> order.getItems() != null)
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getId)
                .collect(Collectors.toList());

        if (!allOrderItemIds.isEmpty()) {
            Set<Long> commentedItemIds = commentRepository.findCommentedOrderItemIds(allOrderItemIds).stream()
                    .collect(Collectors.toSet());
            orders.forEach(order -> {
                if (order.getItems() != null) {
                    order.getItems().forEach(item -> {
                        item.setHasComment(commentedItemIds.contains(item.getId()));
                    });
                }
            });
        }

        return Result.success(orders);
    }

    @Transactional(readOnly = true)
    public Result<Map<String, Object>> getOrderListWithPage(Long userId, int page, int size) {
        if (userId == null) {
             return Result.error("用户ID不能为空");
        }

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        List<Order> orders = orderPage.getContent();

        // Batch fetch comments to avoid N+1
        List<Long> allOrderItemIds = orders.stream()
                .filter(order -> order.getItems() != null)
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getId)
                .collect(Collectors.toList());

        if (!allOrderItemIds.isEmpty()) {
            Set<Long> commentedItemIds = commentRepository.findCommentedOrderItemIds(allOrderItemIds).stream()
                    .collect(Collectors.toSet());
            orders.forEach(order -> {
                if (order.getItems() != null) {
                    order.getItems().forEach(item -> {
                        item.setHasComment(commentedItemIds.contains(item.getId()));
                    });
                }
            });
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", orders);
        data.put("total", orderPage.getTotalElements());
        data.put("pages", orderPage.getTotalPages());
        data.put("current", orderPage.getNumber() + 1);

        return Result.success(data);
    }

    @Transactional(readOnly = true)
    public Result<Order> getOrderDetail(Long userId, Long orderId) {
        if (userId == null || orderId == null) {
             return Result.error("参数不完整");
        }
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getUserId().equals(userId)) {
                if (order.getItems() != null) {
                    order.getItems().forEach(item -> {
                        item.setHasComment(commentRepository.existsByOrderItemId(item.getId()));
                    });
                }
                return Result.success(order);
            }
        }
        return Result.error("订单不存在");
    }

    @Transactional
    public Result<String> updateOrderStatus(Long userId, Long orderId, Integer status) {
        if (userId == null || orderId == null || status == null) {
             return Result.error("参数不完整");
        }
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            return Result.error("订单不存在");
        }
        Order order = orderOpt.get();
        if (!order.getUserId().equals(userId)) {
            // In real app, admin can update any order
            return Result.error("无权操作");
        }
        
        // Simple state machine check could be added here
        order.setStatus(status);
        orderRepository.save(order);
        
        return Result.success("状态更新成功", null);
    }

    public Result<List<Order>> getMerchantOrderList(Long merchantId, Integer status) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }
        List<Order> orders;
        if (status != null) {
            orders = orderRepository.findByMerchantIdAndStatusOrderByCreatedAtDesc(merchantId, status);
        } else {
            orders = orderRepository.findByMerchantIdOrderByCreatedAtDesc(merchantId);
        }
        return Result.success(orders);
    }

    public Result<Map<String, Object>> getMerchantOrderListWithPage(Long merchantId, Integer status, int page, int size) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage;

        if (status != null) {
            orderPage = orderRepository.findByMerchantIdAndStatusOrderByCreatedAtDesc(merchantId, status, pageable);
        } else {
            orderPage = orderRepository.findByMerchantIdOrderByCreatedAtDesc(merchantId, pageable);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", orderPage.getContent());
        data.put("total", orderPage.getTotalElements());
        data.put("pages", orderPage.getTotalPages());
        data.put("current", orderPage.getNumber() + 1);

        return Result.success(data);
    }

    @Transactional
    public Result<String> shipOrder(Long merchantId, Long orderId) {
        if (merchantId == null || orderId == null) {
            return Result.error("参数不完整");
        }
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            return Result.error("订单不存在");
        }
        Order order = orderOpt.get();
        if (!order.getMerchantId().equals(merchantId)) {
            return Result.error("无权操作此订单");
        }
        
        // Check current status
        if (order.getStatus() != 1) { // 1: Paid/To Ship
            return Result.error("订单状态不正确，无法发货");
        }
        
        order.setStatus(2); // Shipped/To Receive
        orderRepository.save(order);
        
        return Result.success("发货成功", null);
    }
    
    // Admin features
    public Result<List<Order>> getAllOrders(Integer status) {
        if (status != null) {
            return Result.success(orderRepository.findByStatusOrderByCreatedAtDesc(status));
        }
        return Result.success(orderRepository.findAllByOrderByCreatedAtDesc());
    }

    public Result<Map<String, Object>> getAllOrdersWithPage(Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage;

        if (status != null) {
            orderPage = orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            orderPage = orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", orderPage.getContent());
        data.put("total", orderPage.getTotalElements());
        data.put("pages", orderPage.getTotalPages());
        data.put("current", orderPage.getNumber() + 1);

        return Result.success(data);
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%04d", new Random().nextInt(10000));
    }
}
