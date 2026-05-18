package com.food.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 美食DTO
 */
@Data
public class FoodDTO {

    private Long id;

    @NotBlank(message = "美食名称不能为空")
    @Size(max = 100, message = "美食名称长度不能超过100")
    private String name;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    private String categoryName;

    private String description;

    private String image;

    private BigDecimal price;

    private String cookingTime;

    private String difficulty;

    private String ingredients;

    private String steps;

    private String tips;

    private Integer viewCount;

    private Integer favoriteCount;

    private BigDecimal avgRating;

    private Integer status;

    private Long creatorId;

    private String creatorName;

    private Boolean isFavorite;
}
