package com.food.repository;

import com.food.entity.Food;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 美食JPA Repository
 */
@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    Page<Food> findByStatusAndDeletedOrderByCreateTimeDesc(Integer status, Integer deleted, Pageable pageable);

    Page<Food> findByCategoryIdAndStatusAndDeletedOrderByCreateTimeDesc(Long categoryId, Integer status, Integer deleted, Pageable pageable);

    @Query("SELECT f FROM Food f WHERE f.status = :status AND f.deleted = 0 AND (f.name LIKE %:keyword% OR f.description LIKE %:keyword%)")
    Page<Food> searchByKeyword(@Param("keyword") String keyword, @Param("status") Integer status, Pageable pageable);

    List<Food> findTop10ByStatusAndDeletedOrderByViewCountDesc(Integer status, Integer deleted);

    List<Food> findTop10ByStatusAndDeletedOrderByAvgRatingDesc(Integer status, Integer deleted);

    @Modifying
    @Query("UPDATE Food f SET f.viewCount = f.viewCount + 1 WHERE f.id = :id")
    void incrementViewCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Food f SET f.favoriteCount = f.favoriteCount + :delta WHERE f.id = :id")
    void updateFavoriteCount(@Param("id") Long id, @Param("delta") Integer delta);

    @Modifying
    @Query("UPDATE Food f SET f.avgRating = :rating WHERE f.id = :id")
    void updateAvgRating(@Param("id") Long id, @Param("rating") BigDecimal rating);

    Long countByCategoryIdAndDeleted(Long categoryId, Integer deleted);
}
