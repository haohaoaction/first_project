package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.UserCollect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserCollectRepository extends JpaRepository<UserCollect, Long> {
    List<UserCollect> findByUserIdOrderByCreateTimeDesc(Long userId);
    Optional<UserCollect> findByUserIdAndGoodsId(Long userId, Long goodsId);
    void deleteByUserIdAndGoodsId(Long userId, Long goodsId);
}
