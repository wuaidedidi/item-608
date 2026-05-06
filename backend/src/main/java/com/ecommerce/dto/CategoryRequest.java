package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 分类请求DTO
 */
public class CategoryRequest {
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    private String description;

    public CategoryRequest() {}

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
