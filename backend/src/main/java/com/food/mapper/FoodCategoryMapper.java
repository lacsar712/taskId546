package com.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.entity.FoodCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 美食分类MyBatis-Plus Mapper
 */
@Mapper
public interface FoodCategoryMapper extends BaseMapper<FoodCategory> {
}
