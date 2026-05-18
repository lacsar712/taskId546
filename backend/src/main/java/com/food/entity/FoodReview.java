package com.food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * 美食评价实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "food_review")
@TableName("food_review")
public class FoodReview extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @TableId(type = IdType.AUTO)
    private Long id;

    @Column(name = "food_id", nullable = false)
    private Long foodId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "rating", precision = 2, scale = 1, nullable = false)
    private BigDecimal rating;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "images", length = 1000)
    private String images;

    @Column(name = "status")
    private Integer status = 1;
}
