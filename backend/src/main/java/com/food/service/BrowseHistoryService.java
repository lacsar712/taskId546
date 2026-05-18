package com.food.service;

import com.food.dto.BrowseHistoryDTO;
import com.food.dto.PageResult;
import com.food.entity.BrowseHistory;
import com.food.entity.Food;
import com.food.entity.FoodCategory;
import com.food.entity.User;
import com.food.repository.BrowseHistoryRepository;
import com.food.repository.FoodCategoryRepository;
import com.food.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BrowseHistoryService {

    @Autowired
    private BrowseHistoryRepository browseHistoryRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private FoodCategoryRepository categoryRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public void addBrowseHistory(Long foodId) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("请先登录");
        }

        LocalDateTime now = LocalDateTime.now();
        int updated = browseHistoryRepository.updateBrowseTime(user.getId(), foodId, now);
        if (updated == 0) {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(user.getId());
            history.setFoodId(foodId);
            history.setBrowseTime(now);
            browseHistoryRepository.save(history);
        }
    }

    public PageResult<BrowseHistoryDTO> getMyBrowseHistory(int page, int size) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("请先登录");
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<BrowseHistory> historyPage = browseHistoryRepository
                .findByUserIdAndDeletedOrderByBrowseTimeDesc(user.getId(), 0, pageable);

        List<Long> foodIds = historyPage.getContent().stream()
                .map(BrowseHistory::getFoodId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Food> foodMap = foodRepository.findAllById(foodIds).stream()
                .collect(Collectors.toMap(Food::getId, food -> food));

        Map<Long, String> categoryMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(FoodCategory::getId, FoodCategory::getName));

        List<BrowseHistoryDTO> records = historyPage.getContent().stream()
                .map(history -> {
                    BrowseHistoryDTO dto = new BrowseHistoryDTO();
                    dto.setId(history.getId());
                    dto.setFoodId(history.getFoodId());
                    dto.setBrowseTime(history.getBrowseTime());

                    Food food = foodMap.get(history.getFoodId());
                    if (food != null) {
                        dto.setFoodName(food.getName());
                        dto.setFoodImage(food.getImage());
                        dto.setPrice(food.getPrice());
                        dto.setViewCount(food.getViewCount());
                        dto.setFavoriteCount(food.getFavoriteCount());
                        dto.setAvgRating(food.getAvgRating());
                        dto.setCategoryName(categoryMap.get(food.getCategoryId()));
                    }

                    return dto;
                })
                .collect(Collectors.toList());

        return new PageResult<>(records, historyPage.getTotalElements(), (long) page, (long) size);
    }

    @Transactional
    public void deleteBrowseHistory(Long foodId) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("请先登录");
        }
        browseHistoryRepository.softDeleteByUserIdAndFoodId(user.getId(), foodId);
    }

    @Transactional
    public void clearAllBrowseHistory() {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("请先登录");
        }
        browseHistoryRepository.softDeleteAllByUserId(user.getId());
    }

    @Transactional
    public void mergeLocalHistory(List<Long> foodIds) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("请先登录");
        }

        if (foodIds == null || foodIds.isEmpty()) {
            return;
        }

        List<Long> existingFoodIds = browseHistoryRepository.findFoodIdsByUserId(user.getId());

        LocalDateTime now = LocalDateTime.now();
        List<BrowseHistory> newHistories = new ArrayList<>();

        for (Long foodId : foodIds) {
            if (existingFoodIds.contains(foodId)) {
                browseHistoryRepository.updateBrowseTime(user.getId(), foodId, now);
            } else {
                BrowseHistory history = new BrowseHistory();
                history.setUserId(user.getId());
                history.setFoodId(foodId);
                history.setBrowseTime(now);
                newHistories.add(history);
            }
        }

        if (!newHistories.isEmpty()) {
            browseHistoryRepository.saveAll(newHistories);
        }
    }

    public Long getCount() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return 0L;
        }
        return browseHistoryRepository.countByUserIdAndDeleted(user.getId(), 0);
    }
}
