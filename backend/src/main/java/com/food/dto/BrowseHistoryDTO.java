package com.food.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BrowseHistoryDTO {

    private Long id;

    private Long foodId;

    private String foodName;

    private String foodImage;

    private String categoryName;

    private BigDecimal price;

    private Integer viewCount;

    private Integer favoriteCount;

    private BigDecimal avgRating;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime browseTime;
}
