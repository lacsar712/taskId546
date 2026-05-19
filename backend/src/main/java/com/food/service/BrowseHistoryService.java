package com.food.service;

import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.entity.Food;
import com.food.entity.FoodBrowseHistory;
import com.food.entity.User;
import com.food.repository.FoodBrowseHistoryRepository;
import com.food.repository.FoodRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 浏览历史服务
 * <p>浏览历史相关读写均在此 Service 中完成，不得在 FoodService 中写入浏览历史记录。</p>
 */
@Service
public class BrowseHistoryService {

    @Autowired
    private FoodBrowseHistoryRepository browseHistoryRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private UserService userService;

    /**
     * 记录一次浏览：同一美食再次访问只更新时间并置顶
     *
     * @param foodId 美食ID
     */
    @Transactional
    public void recordBrowse(Long foodId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        Food food = foodRepository.findById(foodId).orElse(null);
        if (food == null || food.getDeleted() != null && food.getDeleted() == 1) {
            return;
        }

        Long userId = currentUser.getId();
        Optional<FoodBrowseHistory> existOpt = browseHistoryRepository
                .findByUserIdAndFoodIdAndDeleted(userId, foodId, 0);

        if (existOpt.isPresent()) {
            FoodBrowseHistory exist = existOpt.get();
            exist.setUpdateTime(LocalDateTime.now());
            exist.setCreateTime(exist.getCreateTime());
            browseHistoryRepository.save(exist);
        } else {
            FoodBrowseHistory history = new FoodBrowseHistory();
            history.setUserId(userId);
            history.setFoodId(foodId);
            browseHistoryRepository.save(history);
        }
    }

    /**
     * 分页获取当前登录用户的浏览历史（按最近访问时间倒序）
     */
    public PageResult<FoodDTO> getBrowseHistory(int page, int size) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<FoodBrowseHistory> historyPage = browseHistoryRepository
                .findByUserIdAndDeletedOrderByUpdateTimeDesc(currentUser.getId(), 0, pageable);

        List<Long> foodIds = historyPage.getContent().stream()
                .map(FoodBrowseHistory::getFoodId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Food> foodMap = foodRepository.findAllById(foodIds).stream()
                .filter(f -> f.getDeleted() == null || f.getDeleted() == 0)
                .collect(Collectors.toMap(Food::getId, f -> f));

        List<FoodDTO> records = historyPage.getContent().stream()
                .map(h -> {
                    Food food = foodMap.get(h.getFoodId());
                    if (food == null) {
                        return null;
                    }
                    FoodDTO dto = new FoodDTO();
                    BeanUtils.copyProperties(food, dto);
                    return dto;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());

        return new PageResult<>(records, historyPage.getTotalElements(), (long) page, (long) size);
    }

    /**
     * 获取当前登录用户浏览历史条数
     */
    public Long getBrowseHistoryCount() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return 0L;
        }
        return browseHistoryRepository.countByUserIdAndDeleted(currentUser.getId(), 0);
    }

    /**
     * 删除单条浏览记录
     */
    @Transactional
    public void deleteHistory(Long historyId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        FoodBrowseHistory history = browseHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!history.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权操作他人的浏览记录");
        }

        history.setDeleted(1);
        browseHistoryRepository.save(history);
    }

    /**
     * 一键清空当前登录用户所有浏览历史
     */
    @Transactional
    public void clearAllHistory() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        List<FoodBrowseHistory> list = browseHistoryRepository
                .findByUserIdAndDeleted(currentUser.getId(), 0);
        list.forEach(h -> h.setDeleted(1));
        browseHistoryRepository.saveAll(list);
    }

    /**
     * 批量合并未登录时保存的本地浏览历史（去重）
     * <p>仅在当前登录用户尚未有浏览历史记录时执行合并。</p>
     *
     * @param foodIds 本地浏览的美食ID列表（按浏览时间从新到旧）
     * @return 实际合并条数
     */
    @Transactional
    public int mergeLocalHistory(List<Long> foodIds) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null || foodIds == null || foodIds.isEmpty()) {
            return 0;
        }

        Long userId = currentUser.getId();

        Long existedCount = browseHistoryRepository.countByUserIdAndDeleted(userId, 0);
        if (existedCount != null && existedCount > 0) {
            return 0;
        }

        List<Food> foods = foodRepository.findAllById(foodIds).stream()
                .filter(f -> f.getDeleted() == null || f.getDeleted() == 0)
                .collect(Collectors.toList());

        if (foods.isEmpty()) {
            return 0;
        }

        List<Long> validFoodIds = foods.stream().map(Food::getId).collect(Collectors.toList());

        List<FoodBrowseHistory> existingInDb = browseHistoryRepository
                .findByUserIdAndFoodIdInAndDeleted(userId, validFoodIds, 0);
        List<Long> existingFoodIds = existingInDb.stream()
                .map(FoodBrowseHistory::getFoodId)
                .collect(Collectors.toList());

        int merged = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Long foodId : foodIds) {
            if (!validFoodIds.contains(foodId) || existingFoodIds.contains(foodId)) {
                continue;
            }
            FoodBrowseHistory history = new FoodBrowseHistory();
            history.setUserId(userId);
            history.setFoodId(foodId);
            history.setCreateTime(now);
            history.setUpdateTime(now);
            browseHistoryRepository.save(history);
            merged++;
            existingFoodIds.add(foodId);
        }
        return merged;
    }
}
