package com.food.repository;

import com.food.entity.BrowseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BrowseHistoryRepository extends JpaRepository<BrowseHistory, Long> {

    Optional<BrowseHistory> findByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    Page<BrowseHistory> findByUserIdAndDeletedOrderByBrowseTimeDesc(Long userId, Integer deleted, Pageable pageable);

    @Modifying
    @Query("UPDATE BrowseHistory bh SET bh.browseTime = :browseTime, bh.deleted = 0 WHERE bh.userId = :userId AND bh.foodId = :foodId")
    int updateBrowseTime(@Param("userId") Long userId, @Param("foodId") Long foodId, @Param("browseTime") LocalDateTime browseTime);

    @Modifying
    @Query("UPDATE BrowseHistory bh SET bh.deleted = 1 WHERE bh.userId = :userId AND bh.foodId = :foodId")
    int softDeleteByUserIdAndFoodId(@Param("userId") Long userId, @Param("foodId") Long foodId);

    @Modifying
    @Query("UPDATE BrowseHistory bh SET bh.deleted = 1 WHERE bh.userId = :userId")
    int softDeleteAllByUserId(@Param("userId") Long userId);

    @Query("SELECT bh.foodId FROM BrowseHistory bh WHERE bh.userId = :userId AND bh.deleted = 0")
    List<Long> findFoodIdsByUserId(@Param("userId") Long userId);

    Long countByUserIdAndDeleted(Long userId, Integer deleted);
}
