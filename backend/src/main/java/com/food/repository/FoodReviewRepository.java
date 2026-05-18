package com.food.repository;

import com.food.entity.FoodReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 美食评价JPA Repository
 */
@Repository
public interface FoodReviewRepository extends JpaRepository<FoodReview, Long> {

    Page<FoodReview> findByFoodIdAndStatusAndDeletedOrderByCreateTimeDesc(Long foodId, Integer status, Integer deleted, Pageable pageable);

    Page<FoodReview> findByUserIdAndDeletedOrderByCreateTimeDesc(Long userId, Integer deleted, Pageable pageable);

    List<FoodReview> findTop5ByFoodIdAndStatusAndDeletedOrderByCreateTimeDesc(Long foodId, Integer status, Integer deleted);

    boolean existsByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    @Query("SELECT AVG(r.rating) FROM FoodReview r WHERE r.foodId = :foodId AND r.status = 1 AND r.deleted = 0")
    BigDecimal calculateAvgRating(@Param("foodId") Long foodId);

    Long countByFoodIdAndStatusAndDeleted(Long foodId, Integer status, Integer deleted);
}
