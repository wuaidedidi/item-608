package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.CategoryRequest;
import com.ecommerce.entity.Category;
import com.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    /**
     * 获取所有分类
     */
    @GetMapping
    public ApiResponse<List<Category>> findAll() {
        return ApiResponse.success(categoryService.findAll());
    }
    
    /**
     * 根据ID获取分类
     */
    @GetMapping("/{id}")
    public ApiResponse<Category> findById(@PathVariable("id") Long categoryId) {
        return ApiResponse.success(categoryService.findById(categoryId));
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    public ApiResponse<Category> create(@Valid @RequestBody CategoryRequest request) {
        Category category = categoryService.create(request);
        return ApiResponse.success("分类创建成功", category);
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public ApiResponse<Category> update(@PathVariable("id") Long categoryId,
                                        @Valid @RequestBody CategoryRequest request) {
        Category category = categoryService.update(categoryId, request);
        return ApiResponse.success("分类更新成功", category);
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long categoryId) {
        categoryService.delete(categoryId);
        return ApiResponse.success("分类删除成功");
    }
}
