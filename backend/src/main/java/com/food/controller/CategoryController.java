package com.food.controller;

import com.food.dto.CategoryDTO;
import com.food.dto.Result;
import com.food.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 分类控制器
 */
@Tag(name = "分类管理", description = "美食分类相关接口")
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);

    @Autowired
    private CategoryService categoryService;

    @Operation(summary = "获取所有分类")
    @GetMapping
    public Result<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    @Operation(summary = "获取分类详情")
    @GetMapping("/{id}")
    public Result<CategoryDTO> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.notFound();
        }
        return Result.success(category);
    }

    @Operation(summary = "创建分类")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO dto) {
        try {
            CategoryDTO category = categoryService.createCategory(dto);
            logger.info("创建分类成功: {}", category.getName());
            return Result.success("创建成功", category);
        } catch (Exception e) {
            logger.error("创建分类失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CategoryDTO> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        try {
            CategoryDTO category = categoryService.updateCategory(id, dto);
            logger.info("更新分类成功: {}", category.getName());
            return Result.success("更新成功", category);
        } catch (Exception e) {
            logger.error("更新分类失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            logger.info("删除分类成功: {}", id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除分类失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
