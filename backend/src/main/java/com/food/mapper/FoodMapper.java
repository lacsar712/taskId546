package com.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.dto.FoodDTO;
import com.food.entity.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 美食MyBatis-Plus Mapper
 */
@Mapper
public interface FoodMapper extends BaseMapper<Food> {

    @Select("SELECT f.*, c.name as category_name, u.nickname as creator_name " +
            "FROM food f " +
            "LEFT JOIN food_category c ON f.category_id = c.id " +
            "LEFT JOIN sys_user u ON f.creator_id = u.id " +
            "WHERE f.deleted = 0 AND f.status = 1 " +
            "ORDER BY f.create_time DESC")
    IPage<FoodDTO> selectFoodWithDetails(Page<FoodDTO> page);

    @Select("SELECT f.*, c.name as category_name, u.nickname as creator_name " +
            "FROM food f " +
            "LEFT JOIN food_category c ON f.category_id = c.id " +
            "LEFT JOIN sys_user u ON f.creator_id = u.id " +
            "WHERE f.id = #{id} AND f.deleted = 0")
    FoodDTO selectFoodDetail(@Param("id") Long id);
}
