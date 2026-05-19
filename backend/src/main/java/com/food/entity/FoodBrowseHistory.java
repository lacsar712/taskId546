package com.food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 美食浏览历史实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "food_browse_history", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "food_id"})
})
@TableName("food_browse_history")
public class FoodBrowseHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @TableId(type = IdType.AUTO)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "food_id", nullable = false)
    private Long foodId;
}
