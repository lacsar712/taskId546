package com.food.controller;

import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.dto.Result;
import com.food.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 美食控制器
 */
@Tag(name = "美食管理", description = "美食相关接口")
@RestController
@RequestMapping("/foods")
public class FoodController {

    private static final Logger logger = LoggerFactory.getLogger(FoodController.class);

    @Autowired
    private FoodService foodService;

    @Operation(summary = "获取美食列表")
    @GetMapping
    public Result<PageResult<FoodDTO>> getFoodList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        PageResult<FoodDTO> result = foodService.getFoodList(page, size, categoryId, keyword);
        return Result.success(result);
    }

    @Operation(summary = "获取美食详情")
    @GetMapping("/{id}")
    public Result<FoodDTO> getFoodById(@PathVariable Long id) {
        FoodDTO food = foodService.getFoodById(id);
        if (food == null) {
            return Result.notFound();
        }
        return Result.success(food);
    }

    @Operation(summary = "获取热门美食")
    @GetMapping("/hot")
    public Result<List<FoodDTO>> getHotFoods() {
        List<FoodDTO> foods = foodService.getHotFoods();
        return Result.success(foods);
    }

    @Operation(summary = "获取推荐美食")
    @GetMapping("/recommend")
    public Result<List<FoodDTO>> getRecommendFoods() {
        List<FoodDTO> foods = foodService.getRecommendFoods();
        return Result.success(foods);
    }

    @Operation(summary = "创建美食")
    @PostMapping
    public Result<FoodDTO> createFood(@Valid @RequestBody FoodDTO dto) {
        try {
            FoodDTO food = foodService.createFood(dto);
            logger.info("创建美食成功: {}", food.getName());
            return Result.success("创建成功", food);
        } catch (Exception e) {
            logger.error("创建美食失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "更新美食")
    @PutMapping("/{id}")
    public Result<FoodDTO> updateFood(@PathVariable Long id, @RequestBody FoodDTO dto) {
        try {
            FoodDTO food = foodService.updateFood(id, dto);
            logger.info("更新美食成功: {}", food.getName());
            return Result.success("更新成功", food);
        } catch (Exception e) {
            logger.error("更新美食失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除美食")
    @DeleteMapping("/{id}")
    public Result<Void> deleteFood(@PathVariable Long id) {
        try {
            foodService.deleteFood(id);
            logger.info("删除美食成功: {}", id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除美食失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
