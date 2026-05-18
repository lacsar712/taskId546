package com.food.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评价DTO
 */
@Data
public class ReviewDTO {

    private Long id;

    @NotNull(message = "美食ID不能为空")
    private Long foodId;

    private String foodName;

    private Long userId;

    private String userName;

    private String userAvatar;

    @NotNull(message = "评分不能为空")
    @DecimalMin(value = "1.0", message = "评分最低为1分")
    @DecimalMax(value = "5.0", message = "评分最高为5分")
    private BigDecimal rating;

    private String content;

    private String images;

    private Integer status;

    private LocalDateTime createTime;
}
