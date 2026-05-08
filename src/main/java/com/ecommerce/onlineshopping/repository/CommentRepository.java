package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByProductId(Long productId, Pageable pageable);
    boolean existsByOrderItemId(Long orderItemId);

    // Find all order item IDs that have comments
    @Query("SELECT c.orderItemId FROM Comment c WHERE c.orderItemId IN :orderItemIds")
    List<Long> findCommentedOrderItemIds(@Param("orderItemIds") List<Long> orderItemIds);
}
