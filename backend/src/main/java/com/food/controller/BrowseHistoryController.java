package com.food.controller;

import com.food.dto.FoodDTO;
import com.food.dto.PageResult;
import com.food.dto.Result;
import com.food.service.BrowseHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 浏览历史控制器
 */
@Tag(name = "浏览历史", description = "美食浏览历史相关接口")
@RestController
@RequestMapping("/browse-history")
public class BrowseHistoryController {

    private static final Logger logger = LoggerFactory.getLogger(BrowseHistoryController.class);

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @Operation(summary = "记录浏览（通常由前端进入美食详情时调用）")
    @PostMapping("/record")
    public Result<Void> recordBrowse(@RequestBody Map<String, Long> body) {
        try {
            Long foodId = body.get("foodId");
            if (foodId == null) {
                return Result.error("foodId不能为空");
            }
            browseHistoryService.recordBrowse(foodId);
            return Result.success(null);
        } catch (Exception e) {
            logger.error("记录浏览失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "分页获取我的浏览历史")
    @GetMapping
    public Result<PageResult<FoodDTO>> getBrowseHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        try {
            PageResult<FoodDTO> result = browseHistoryService.getBrowseHistory(page, size);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取浏览历史数量")
    @GetMapping("/count")
    public Result<Long> getBrowseHistoryCount() {
        return Result.success(browseHistoryService.getBrowseHistoryCount());
    }

    @Operation(summary = "删除单条浏览记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteHistory(@PathVariable Long id) {
        try {
            browseHistoryService.deleteHistory(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            logger.error("删除浏览记录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "一键清空浏览历史")
    @DeleteMapping("/clear")
    public Result<Void> clearAllHistory() {
        try {
            browseHistoryService.clearAllHistory();
            return Result.success("已清空", null);
        } catch (Exception e) {
            logger.error("清空浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "合并未登录时本地存储的浏览历史（仅首次进入详情页时使用）")
    @PostMapping("/merge")
    public Result<Integer> mergeLocalHistory(@RequestBody Map<String, List<Long>> body) {
        try {
            List<Long> foodIds = body.get("foodIds");
            int merged = browseHistoryService.mergeLocalHistory(foodIds);
            return Result.success(merged);
        } catch (Exception e) {
            logger.error("合并本地浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
