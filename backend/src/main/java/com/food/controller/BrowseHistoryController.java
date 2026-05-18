package com.food.controller;

import com.food.dto.BrowseHistoryDTO;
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

@Tag(name = "浏览历史管理", description = "美食浏览历史相关接口")
@RestController
@RequestMapping("/browse-history")
public class BrowseHistoryController {

    private static final Logger logger = LoggerFactory.getLogger(BrowseHistoryController.class);

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @Operation(summary = "记录浏览历史")
    @PostMapping("/{foodId}")
    public Result<Void> addBrowseHistory(@PathVariable Long foodId) {
        try {
            browseHistoryService.addBrowseHistory(foodId);
            return Result.success();
        } catch (Exception e) {
            logger.error("记录浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取我的浏览历史")
    @GetMapping
    public Result<PageResult<BrowseHistoryDTO>> getMyBrowseHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageResult<BrowseHistoryDTO> result = browseHistoryService.getMyBrowseHistory(page, size);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除单条浏览历史")
    @DeleteMapping("/{foodId}")
    public Result<Void> deleteBrowseHistory(@PathVariable Long foodId) {
        try {
            browseHistoryService.deleteBrowseHistory(foodId);
            logger.info("删除浏览历史成功: {}", foodId);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            logger.error("删除浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "清空所有浏览历史")
    @DeleteMapping("/clear")
    public Result<Void> clearAllBrowseHistory() {
        try {
            browseHistoryService.clearAllBrowseHistory();
            logger.info("清空浏览历史成功");
            return Result.success("清空成功", null);
        } catch (Exception e) {
            logger.error("清空浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "合并本地浏览历史")
    @PostMapping("/merge")
    public Result<Void> mergeLocalHistory(@RequestBody List<Long> foodIds) {
        try {
            browseHistoryService.mergeLocalHistory(foodIds);
            logger.info("合并本地浏览历史成功, 数量: {}", foodIds != null ? foodIds.size() : 0);
            return Result.success("合并成功", null);
        } catch (Exception e) {
            logger.error("合并本地浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取浏览历史数量")
    @GetMapping("/count")
    public Result<Long> getBrowseHistoryCount() {
        Long count = browseHistoryService.getCount();
        return Result.success(count);
    }
}
