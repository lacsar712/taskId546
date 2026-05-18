package com.food.service;

import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.entity.Food;
import com.food.entity.FoodFavorite;
import com.food.entity.User;
import com.food.repository.FoodFavoriteRepository;
import com.food.repository.FoodRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务
 */
@Service
public class FavoriteService {

    @Autowired
    private FoodFavoriteRepository favoriteRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private UserService userService;

    /**
     * 收藏美食
     */
    @Transactional
    public void addFavorite(Long foodId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        // 检查美食是否存在
        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("美食不存在"));

        // 检查是否已收藏
        if (favoriteRepository.existsByUserIdAndFoodIdAndDeleted(currentUser.getId(), foodId, 0)) {
            throw new RuntimeException("已经收藏过该美食");
        }

        FoodFavorite favorite = new FoodFavorite();
        favorite.setUserId(currentUser.getId());
        favorite.setFoodId(foodId);

        favoriteRepository.save(favorite);

        // 更新收藏数
        foodRepository.updateFavoriteCount(foodId, 1);
    }

    /**
     * 取消收藏
     */
    @Transactional
    public void removeFavorite(Long foodId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        FoodFavorite favorite = favoriteRepository.findByUserIdAndFoodIdAndDeleted(
                currentUser.getId(), foodId, 0)
                .orElseThrow(() -> new RuntimeException("未收藏该美食"));

        favorite.setDeleted(1);
        favoriteRepository.save(favorite);

        // 更新收藏数
        foodRepository.updateFavoriteCount(foodId, -1);
    }

    /**
     * 检查是否已收藏
     */
    public boolean isFavorite(Long foodId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return false;
        }

        return favoriteRepository.existsByUserIdAndFoodIdAndDeleted(currentUser.getId(), foodId, 0);
    }

    /**
     * 获取用户的收藏列表
     */
    public PageResult<FoodDTO> getFavoriteList(int page, int size) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<FoodFavorite> favoritePage = favoriteRepository.findByUserIdAndDeletedOrderByCreateTimeDesc(
                currentUser.getId(), 0, pageable);

        List<FoodDTO> records = favoritePage.getContent().stream()
                .map(favorite -> {
                    Food food = foodRepository.findById(favorite.getFoodId()).orElse(null);
                    if (food != null && food.getDeleted() == 0) {
                        FoodDTO dto = new FoodDTO();
                        BeanUtils.copyProperties(food, dto);
                        dto.setIsFavorite(true);
                        return dto;
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());

        return new PageResult<>(records, favoritePage.getTotalElements(), (long) page, (long) size);
    }

    /**
     * 获取用户收藏数量
     */
    public Long getFavoriteCount() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return 0L;
        }

        return favoriteRepository.countByUserIdAndDeleted(currentUser.getId(), 0);
    }
}
