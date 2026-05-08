package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {
    List<UserAddress> findByUserIdOrderByIsDefaultDescCreateTimeDesc(Long userId);
    List<UserAddress> findByUserId(Long userId);
}
