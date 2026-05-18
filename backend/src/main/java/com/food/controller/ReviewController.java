package com.food.controller;

import com.food.dto.PageResult;
import com.food.dto.Result;
import com.food.dto.ReviewDTO;
import com.food.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 评价控制器
 */
@Tag(name = "评价管理", description = "美食评价相关接口")
@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private static final Logger logger = LoggerFactory.getLogger(ReviewController.class);

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "获取美食的评价列表")
    @GetMapping("/food/{foodId}")
    public Result<PageResult<ReviewDTO>> getReviewsByFoodId(
            @PathVariable Long foodId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<ReviewDTO> result = reviewService.getReviewsByFoodId(foodId, page, size);
        return Result.success(result);
    }

    @Operation(summary = "获取美食的最新评价")
    @GetMapping("/food/{foodId}/latest")
    public Result<List<ReviewDTO>> getLatestReviews(@PathVariable Long foodId) {
        List<ReviewDTO> reviews = reviewService.getLatestReviews(foodId);
        return Result.success(reviews);
    }

    @Operation(summary = "创建评价")
    @PostMapping
    public Result<ReviewDTO> createReview(@Valid @RequestBody ReviewDTO dto) {
        try {
            ReviewDTO review = reviewService.createReview(dto);
            logger.info("创建评价成功: foodId={}", dto.getFoodId());
            return Result.success("评价成功", review);
        } catch (Exception e) {
            logger.error("创建评价失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            logger.info("删除评价成功: {}", id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除评价失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
