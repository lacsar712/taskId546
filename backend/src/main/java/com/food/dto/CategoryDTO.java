package com.food.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 分类DTO
 */
@Data
public class CategoryDTO {

    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50")
    private String name;

    @Size(max = 255, message = "描述长度不能超过255")
    private String description;

    private String icon;

    private Integer sortOrder;

    private Integer status;

    private Integer foodCount;
}
