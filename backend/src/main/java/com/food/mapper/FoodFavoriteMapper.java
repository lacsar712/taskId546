package com.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.entity.FoodFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 美食收藏MyBatis-Plus Mapper
 */
@Mapper
public interface FoodFavoriteMapper extends BaseMapper<FoodFavorite> {
}
