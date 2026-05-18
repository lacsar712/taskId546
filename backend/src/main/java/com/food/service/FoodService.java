package com.food.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.entity.Food;
import com.food.entity.FoodCategory;
import com.food.entity.User;
import com.food.mapper.FoodMapper;
import com.food.repository.FoodCategoryRepository;
import com.food.repository.FoodFavoriteRepository;
import com.food.repository.FoodRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 美食服务
 */
@Service
public class FoodService {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private FoodMapper foodMapper;

    @Autowired
    private FoodCategoryRepository categoryRepository;

    @Autowired
    private FoodFavoriteRepository favoriteRepository;

    @Autowired
    private UserService userService;

    /**
     * 分页获取美食列表
     */
    public PageResult<FoodDTO> getFoodList(int page, int size, Long categoryId, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size);
        org.springframework.data.domain.Page<Food> foodPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            foodPage = foodRepository.searchByKeyword(keyword.trim(), 1, pageable);
        } else if (categoryId != null) {
            foodPage = foodRepository.findByCategoryIdAndStatusAndDeletedOrderByCreateTimeDesc(categoryId, 1, 0, pageable);
        } else {
            foodPage = foodRepository.findByStatusAndDeletedOrderByCreateTimeDesc(1, 0, pageable);
        }

        List<FoodDTO> records = foodPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(records, foodPage.getTotalElements(), (long) page, (long) size);
    }

    /**
     * 获取美食详情
     */
    @Transactional
    public FoodDTO getFoodById(Long id) {
        Food food = foodRepository.findById(id).orElse(null);
        if (food == null || food.getDeleted() == 1) {
            return null;
        }

        // 增加浏览量
        foodRepository.incrementViewCount(id);
        food.setViewCount(food.getViewCount() + 1);

        return convertToDTO(food);
    }

    /**
     * 获取热门美食
     */
    @Cacheable(value = "foods", key = "'hot'")
    public List<FoodDTO> getHotFoods() {
        List<Food> foods = foodRepository.findTop10ByStatusAndDeletedOrderByViewCountDesc(1, 0);
        return foods.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 获取推荐美食
     */
    @Cacheable(value = "foods", key = "'recommend'")
    public List<FoodDTO> getRecommendFoods() {
        List<Food> foods = foodRepository.findTop10ByStatusAndDeletedOrderByAvgRatingDesc(1, 0);
        return foods.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 创建美食
     */
    @Transactional
    @CacheEvict(value = "foods", allEntries = true)
    public FoodDTO createFood(FoodDTO dto) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Food food = new Food();
        BeanUtils.copyProperties(dto, food);
        food.setCreatorId(currentUser.getId());
        food.setStatus(1);
        food.setViewCount(0);
        food.setFavoriteCount(0);

        food = foodRepository.save(food);
        return convertToDTO(food);
    }

    /**
     * 更新美食
     */
    @Transactional
    @CacheEvict(value = "foods", allEntries = true)
    public FoodDTO updateFood(Long id, FoodDTO dto) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("美食不存在"));

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        // 检查权限
        if (!food.getCreatorId().equals(currentUser.getId()) && !"ADMIN".equals(currentUser.getRole())) {
            throw new RuntimeException("没有权限修改");
        }

        if (dto.getName() != null) {
            food.setName(dto.getName());
        }
        if (dto.getCategoryId() != null) {
            food.setCategoryId(dto.getCategoryId());
        }
        if (dto.getDescription() != null) {
            food.setDescription(dto.getDescription());
        }
        if (dto.getImage() != null) {
            food.setImage(dto.getImage());
        }
        if (dto.getPrice() != null) {
            food.setPrice(dto.getPrice());
        }
        if (dto.getCookingTime() != null) {
            food.setCookingTime(dto.getCookingTime());
        }
        if (dto.getDifficulty() != null) {
            food.setDifficulty(dto.getDifficulty());
        }
        if (dto.getIngredients() != null) {
            food.setIngredients(dto.getIngredients());
        }
        if (dto.getSteps() != null) {
            food.setSteps(dto.getSteps());
        }
        if (dto.getTips() != null) {
            food.setTips(dto.getTips());
        }

        food = foodRepository.save(food);
        return convertToDTO(food);
    }

    /**
     * 删除美食
     */
    @Transactional
    @CacheEvict(value = "foods", allEntries = true)
    public void deleteFood(Long id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("美食不存在"));

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        // 检查权限
        if (!food.getCreatorId().equals(currentUser.getId()) && !"ADMIN".equals(currentUser.getRole())) {
            throw new RuntimeException("没有权限删除");
        }

        food.setDeleted(1);
        foodRepository.save(food);
    }

    private FoodDTO convertToDTO(Food food) {
        FoodDTO dto = new FoodDTO();
        BeanUtils.copyProperties(food, dto);

        // 获取分类名称
        FoodCategory category = categoryRepository.findById(food.getCategoryId()).orElse(null);
        if (category != null) {
            dto.setCategoryName(category.getName());
        }

        // 获取创建者名称
        User creator = userService.getUserById(food.getCreatorId());
        if (creator != null) {
            dto.setCreatorName(creator.getNickname());
        }

        // 检查当前用户是否已收藏
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            boolean isFavorite = favoriteRepository.existsByUserIdAndFoodIdAndDeleted(
                    currentUser.getId(), food.getId(), 0);
            dto.setIsFavorite(isFavorite);
        } else {
            dto.setIsFavorite(false);
        }

        return dto;
    }
}
