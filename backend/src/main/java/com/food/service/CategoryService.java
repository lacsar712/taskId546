package com.food.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.food.dto.CategoryDTO;
import com.food.entity.FoodCategory;
import com.food.mapper.FoodCategoryMapper;
import com.food.repository.FoodCategoryRepository;
import com.food.repository.FoodRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类服务
 */
@Service
public class CategoryService {

    @Autowired
    private FoodCategoryRepository categoryRepository;

    @Autowired
    private FoodCategoryMapper categoryMapper;

    @Autowired
    private FoodRepository foodRepository;

    /**
     * 获取所有分类
     */
    @Cacheable(value = "categories", key = "'all'")
    public List<CategoryDTO> getAllCategories() {
        List<FoodCategory> categories = categoryRepository.findByStatusOrderBySortOrderAsc(1);
        return categories.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 根据ID获取分类
     */
    @Cacheable(value = "categories", key = "#id")
    public CategoryDTO getCategoryById(Long id) {
        FoodCategory category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            return null;
        }
        return convertToDTO(category);
    }

    /**
     * 创建分类
     */
    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDTO createCategory(CategoryDTO dto) {
        if (categoryRepository.existsByName(dto.getName())) {
            throw new RuntimeException("分类名称已存在");
        }

        FoodCategory category = new FoodCategory();
        BeanUtils.copyProperties(dto, category);
        category.setStatus(1);

        category = categoryRepository.save(category);
        return convertToDTO(category);
    }

    /**
     * 更新分类
     */
    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {
        FoodCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        if (dto.getName() != null) {
            category.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            category.setDescription(dto.getDescription());
        }
        if (dto.getIcon() != null) {
            category.setIcon(dto.getIcon());
        }
        if (dto.getSortOrder() != null) {
            category.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            category.setStatus(dto.getStatus());
        }

        category = categoryRepository.save(category);
        return convertToDTO(category);
    }

    /**
     * 删除分类
     */
    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategory(Long id) {
        FoodCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        // 检查是否有关联的美食
        Long count = foodRepository.countByCategoryIdAndDeleted(id, 0);
        if (count > 0) {
            throw new RuntimeException("该分类下还有美食，无法删除");
        }

        category.setDeleted(1);
        categoryRepository.save(category);
    }

    private CategoryDTO convertToDTO(FoodCategory category) {
        CategoryDTO dto = new CategoryDTO();
        BeanUtils.copyProperties(category, dto);
        // 获取该分类下的美食数量
        Long count = foodRepository.countByCategoryIdAndDeleted(category.getId(), 0);
        dto.setFoodCount(count.intValue());
        return dto;
    }
}
