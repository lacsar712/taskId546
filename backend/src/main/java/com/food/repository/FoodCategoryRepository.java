package com.food.repository;

import com.food.entity.FoodCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 美食分类JPA Repository
 */
@Repository
public interface FoodCategoryRepository extends JpaRepository<FoodCategory, Long> {

    List<FoodCategory> findByStatusOrderBySortOrderAsc(Integer status);

    boolean existsByName(String name);
}
