package com.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户MyBatis-Plus Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
