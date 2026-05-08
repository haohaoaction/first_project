package com.ecommerce.onlineshopping.repository;

import com.ecommerce.onlineshopping.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByParentId(Long parentId);
    List<Category> findByLevelOrderBySortOrderAsc(Integer level);
}
