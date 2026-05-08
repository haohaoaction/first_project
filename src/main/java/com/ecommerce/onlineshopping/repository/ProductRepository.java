package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find by category
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // Find multiple products by IDs
    List<Product> findByIdIn(List<Long> ids);
    
    // Search by name (On Shelf only)
    @Query("SELECT p FROM Product p WHERE (p.status = 1) AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    // Find filtered (Category + Keyword + Price Range + Shop) - On Shelf only
    @Query("SELECT p FROM Product p WHERE (p.status = 1) " +
           "AND (:categoryId IS NULL OR p.categoryId = :categoryId) " +
           "AND (:keyword IS NULL OR (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice) " +
           "AND (:shopId IS NULL OR p.shopId = :shopId)")
    Page<Product> findFiltered(@Param("categoryId") Long categoryId, 
                               @Param("keyword") String keyword, 
                               @Param("minPrice") java.math.BigDecimal minPrice,
                               @Param("maxPrice") java.math.BigDecimal maxPrice,
                               @Param("shopId") Long shopId,
                               Pageable pageable);
                                           
    // Top 10 by sales - On Shelf only
    List<Product> findTop10ByStatusOrderBySalesCountDesc(Integer status);

    // Find by shop
    Page<Product> findByShopIdAndStatus(Long shopId, Integer status, Pageable pageable);

    // Find by shop and name
    Page<Product> findByShopIdAndNameContainingAndStatus(Long shopId, String name, Integer status, Pageable pageable);

    // Find by shop and name (All status)
    Page<Product> findByShopIdAndNameContaining(Long shopId, String name, Pageable pageable);

    // Find by shop (All status)
    Page<Product> findByShopId(Long shopId, Pageable pageable);

    // Recommend by Hot (Sales + View) - Scheme 1
    @Query(value = "SELECT * FROM goods_info p WHERE p.status = 1 ORDER BY (p.sales_count * 0.7 + p.view_count * 0.3) DESC", nativeQuery = true)
    List<Product> findRecommendedByHot(Pageable pageable);

    // Recommend by ItemCF (Users who bought this also bought...) - Scheme 2
    @Query(value = "SELECT p.* FROM goods_info p " +
                   "JOIN order_item oi2 ON p.id = oi2.product_id " +
                   "WHERE oi2.order_id IN ( " +
                   "    SELECT oi1.order_id FROM order_item oi1 WHERE oi1.product_id = :productId " +
                   ") " +
                   "AND p.id != :productId " +
                   "AND p.status = 1 " +
                   "GROUP BY p.id " +
                   "ORDER BY COUNT(oi2.order_id) DESC", nativeQuery = true)
    List<Product> findRecommendedByItemCF(@Param("productId") Long productId, Pageable pageable);
}
