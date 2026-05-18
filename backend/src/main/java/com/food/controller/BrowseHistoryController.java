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

@Tag(name = "浏览历史", description = "浏览历史相关接口")
@RestController
@RequestMapping("/browse-history")
public class BrowseHistoryController {

    private static final Logger logger = LoggerFactory.getLogger(BrowseHistoryController.class);

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @Operation(summary = "记录浏览历史")
    @PostMapping("/{foodId}")
    public Result<Void> recordBrowse(@PathVariable Long foodId) {
        try {
            browseHistoryService.recordBrowse(foodId);
            return Result.success("记录成功", null);
        } catch (Exception e) {
            logger.error("记录浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "合并localStorage浏览记录到服务端")
    @PostMapping("/merge")
    public Result<Void> mergeFromLocalStorage(@RequestBody List<Long> foodIds) {
        try {
            browseHistoryService.mergeFromLocalStorage(foodIds);
            return Result.success("合并成功", null);
        } catch (Exception e) {
            logger.error("合并浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取浏览历史列表")
    @GetMapping
    public Result<PageResult<BrowseHistoryDTO>> getBrowseHistoryList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        try {
            PageResult<BrowseHistoryDTO> result = browseHistoryService.getBrowseHistoryList(page, size);
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除单条浏览记录")
    @DeleteMapping("/{foodId}")
    public Result<Void> deleteByFoodId(@PathVariable Long foodId) {
        try {
            browseHistoryService.deleteByFoodId(foodId);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            logger.error("删除浏览记录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "清空全部浏览记录")
    @DeleteMapping
    public Result<Void> clearAll() {
        try {
            browseHistoryService.clearAll();
            return Result.success("清空成功", null);
        } catch (Exception e) {
            logger.error("清空浏览历史失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
