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
import java.util.List;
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
    public void recordBrowse(Long foodId) {
        User currentUser = userService.getCurrentUser();

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("美食不存在"));

        if (currentUser != null) {
            BrowseHistory existing = browseHistoryRepository
                    .findByUserIdAndFoodIdAndDeleted(currentUser.getId(), foodId, 0)
                    .orElse(null);

            if (existing != null) {
                existing.setUpdateTime(LocalDateTime.now());
                browseHistoryRepository.save(existing);
            } else {
                BrowseHistory history = new BrowseHistory();
                history.setUserId(currentUser.getId());
                history.setFoodId(foodId);
                browseHistoryRepository.save(history);
            }
        }
    }

    @Transactional
    public void mergeFromLocalStorage(List<Long> foodIds) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null || foodIds == null || foodIds.isEmpty()) {
            return;
        }

        List<BrowseHistory> existingHistories = browseHistoryRepository
                .findByUserIdAndFoodIdInAndDeleted(currentUser.getId(), foodIds, 0);

        List<Long> existingFoodIds = existingHistories.stream()
                .map(BrowseHistory::getFoodId)
                .collect(Collectors.toList());

        List<Long> validFoodIds = foodIds.stream()
                .filter(foodId -> !existingFoodIds.contains(foodId))
                .filter(foodId -> foodRepository.existsById(foodId))
                .collect(Collectors.toList());

        for (Long foodId : validFoodIds) {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(currentUser.getId());
            history.setFoodId(foodId);
            browseHistoryRepository.save(history);
        }
    }

    public PageResult<BrowseHistoryDTO> getBrowseHistoryList(int page, int size) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<BrowseHistory> historyPage = browseHistoryRepository
                .findByUserIdAndDeletedOrderByUpdateTimeDesc(currentUser.getId(), 0, pageable);

        List<BrowseHistoryDTO> records = historyPage.getContent().stream()
                .map(history -> {
                    Food food = foodRepository.findById(history.getFoodId()).orElse(null);
                    if (food != null && food.getDeleted() == 0 && food.getStatus() == 1) {
                        return convertToDTO(history, food);
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());

        return new PageResult<>(records, historyPage.getTotalElements(), (long) page, (long) size);
    }

    @Transactional
    public void deleteByFoodId(Long foodId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        BrowseHistory history = browseHistoryRepository
                .findByUserIdAndFoodIdAndDeleted(currentUser.getId(), foodId, 0)
                .orElseThrow(() -> new RuntimeException("浏览记录不存在"));

        history.setDeleted(1);
        browseHistoryRepository.save(history);
    }

    @Transactional
    public void clearAll() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        browseHistoryRepository.deleteAllByUserId(currentUser.getId());
    }

    private BrowseHistoryDTO convertToDTO(BrowseHistory history, Food food) {
        BrowseHistoryDTO dto = new BrowseHistoryDTO();
        dto.setId(history.getId());
        dto.setFoodId(food.getId());
        dto.setFoodName(food.getName());
        dto.setFoodImage(food.getImage());
        dto.setFoodPrice(food.getPrice());
        dto.setCookingTime(food.getCookingTime());
        dto.setDifficulty(food.getDifficulty());
        dto.setAvgRating(food.getAvgRating());
        dto.setViewCount(food.getViewCount());
        dto.setCategoryId(food.getCategoryId());

        FoodCategory category = categoryRepository.findById(food.getCategoryId()).orElse(null);
        if (category != null) {
            dto.setCategoryName(category.getName());
        }

        dto.setBrowseTime(history.getUpdateTime() != null
                ? history.getUpdateTime().toString()
                : history.getCreateTime().toString());

        return dto;
    }
}
