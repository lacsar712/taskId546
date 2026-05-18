package com.food.repository;

import com.food.entity.BrowseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrowseHistoryRepository extends JpaRepository<BrowseHistory, Long> {

    Optional<BrowseHistory> findByUserIdAndFoodIdAndDeleted(Long userId, Long foodId, Integer deleted);

    Page<BrowseHistory> findByUserIdAndDeletedOrderByUpdateTimeDesc(Long userId, Integer deleted, Pageable pageable);

    List<BrowseHistory> findByUserIdAndFoodIdInAndDeleted(Long userId, List<Long> foodIds, Integer deleted);

    Long countByUserIdAndDeleted(Long userId, Integer deleted);

    @Modifying
    @Query("UPDATE BrowseHistory b SET b.deleted = 1 WHERE b.userId = :userId AND b.deleted = 0")
    void deleteAllByUserId(@Param("userId") Long userId);
}
