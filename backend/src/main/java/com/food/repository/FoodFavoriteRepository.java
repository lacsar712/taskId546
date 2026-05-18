package com.food.repository;

import com.food.entity.FoodFavorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 美食收藏JPA Repository
 */
@Repository
public interface FoodFavoriteRepository extends JpaRepository<FoodFavorite, Long> {

    Optional<FoodFavorite> findByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    boolean existsByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    Page<FoodFavorite> findByUserIdAndDeletedOrderByCreateTimeDesc(Long userId, Integer deleted, Pageable pageable);

    List<FoodFavorite> findByUserIdAndFoodIdInAndDeleted(Long userId, List<Long> foodIds, Integer deleted);

    Long countByUserIdAndDeleted(Long userId, Integer deleted);
}
