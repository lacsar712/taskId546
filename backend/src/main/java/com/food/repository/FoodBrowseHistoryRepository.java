package com.food.repository;

import com.food.entity.FoodBrowseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 美食浏览历史JPA Repository
 */
@Repository
public interface FoodBrowseHistoryRepository extends JpaRepository<FoodBrowseHistory, Long> {

    Optional<FoodBrowseHistory> findByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    Page<FoodBrowseHistory> findByUserIdAndDeletedOrderByUpdateTimeDesc(Long userId, Integer deleted, Pageable pageable);

    List<FoodBrowseHistory> findByUserIdAndFoodIdInAndDeleted(Long userId, List<Long> foodIds, Integer deleted);

    Long countByUserIdAndDeleted(Long userId, Integer deleted);

    @Modifying
    @Query("DELETE FROM FoodBrowseHistory h WHERE h.userId = :userId AND h.deleted = 0")
    void deleteAllByUserId(@Param("userId") Long userId);

    List<FoodBrowseHistory> findByUserIdAndDeleted(Long userId, Integer deleted);
}
