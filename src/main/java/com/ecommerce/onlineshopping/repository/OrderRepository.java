package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Optional<Order> findByOrderNo(String orderNo);
    Long countByUserIdAndStatus(Long userId, Integer status);

    // Merchant specific
    List<Order> findByMerchantIdOrderByCreatedAtDesc(Long merchantId);
    Page<Order> findByMerchantIdOrderByCreatedAtDesc(Long merchantId, Pageable pageable);
    List<Order> findByMerchantIdAndStatusOrderByCreatedAtDesc(Long merchantId, Integer status);
    Page<Order> findByMerchantIdAndStatusOrderByCreatedAtDesc(Long merchantId, Integer status, Pageable pageable);
    Long countByMerchantIdAndStatus(Long merchantId, Integer status);

    // Admin specific
    List<Order> findByStatusOrderByCreatedAtDesc(Integer status);
    Page<Order> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);
    List<Order> findAllByOrderByCreatedAtDesc();
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Analytics
    @org.springframework.data.jpa.repository.Query("SELECT DATE(o.createdAt) as date, COUNT(o.id) as orderCount, SUM(o.totalAmount) as totalSales FROM Order o WHERE o.createdAt >= :startDate GROUP BY DATE(o.createdAt) ORDER BY DATE(o.createdAt) ASC")
    List<java.util.Map<String, Object>> getGlobalTrendData(@org.springframework.data.repository.query.Param("startDate") java.time.LocalDateTime startDate);
}
