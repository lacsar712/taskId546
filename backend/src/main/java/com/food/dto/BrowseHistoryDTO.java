package com.food.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class BrowseHistoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long foodId;

    private String foodName;

    private String foodImage;

    private BigDecimal foodPrice;

    private String cookingTime;

    private String difficulty;

    private String browseTime;

    private Long categoryId;

    private String categoryName;

    private BigDecimal avgRating;

    private Integer viewCount;
}
