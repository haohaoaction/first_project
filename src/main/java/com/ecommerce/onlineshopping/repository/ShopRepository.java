package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {
    Optional<Shop> findByMerchantId(Long merchantId);
    Optional<Shop> findByShopName(String shopName);
    boolean existsByShopName(String shopName);
    boolean existsByMerchantId(Long merchantId);
}
