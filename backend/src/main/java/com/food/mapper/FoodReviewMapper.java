package com.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.entity.FoodReview;
import org.apache.ibatis.annotations.Mapper;

/**
 * 美食评价MyBatis-Plus Mapper
 */
@Mapper
public interface FoodReviewMapper extends BaseMapper<FoodReview> {
}
