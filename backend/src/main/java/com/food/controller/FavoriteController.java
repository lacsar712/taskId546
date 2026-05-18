package com.food.controller;

import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.dto.Result;
import com.food.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏控制器
 */
@Tag(name = "收藏管理", description = "美食收藏相关接口")
@RestController
@RequestMapping("/favorites")
public class FavoriteController {

    private static final Logger logger = LoggerFactory.getLogger(FavoriteController.class);

    @Autowired
    private FavoriteService favoriteService;

    @Operation(summary = "收藏美食")
    @PostMapping("/{foodId}")
    public Result<Void> addFavorite(@PathVariable Long foodId) {
        try {
            favoriteService.addFavorite(foodId);
            logger.info("收藏美食成功: {}", foodId);
            return Result.success("收藏成功", null);
        } catch (Exception e) {
            logger.error("收藏美食失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/{foodId}")
    public Result<Void> removeFavorite(@PathVariable Long foodId) {
        try {
            favoriteService.removeFavorite(foodId);
            logger.info("取消收藏成功: {}", foodId);
            return Result.success("取消收藏成功", null);
        } catch (Exception e) {
            logger.error("取消收藏失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "检查是否已收藏")
    @GetMapping("/{foodId}/check")
    public Result<Boolean> checkFavorite(@PathVariable Long foodId) {
        boolean isFavorite = favoriteService.isFavorite(foodId);
        return Result.success(isFavorite);
    }

    @Operation(summary = "获取我的收藏列表")
    @GetMapping
    public Result<PageResult<FoodDTO>> getFavoriteList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        try {
            PageResult<FoodDTO> result = favoriteService.getFavoriteList(page, size);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取收藏列表失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取收藏数量")
    @GetMapping("/count")
    public Result<Long> getFavoriteCount() {
        Long count = favoriteService.getFavoriteCount();
        return Result.success(count);
    }
}
