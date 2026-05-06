package com.ecommerce.service;

import com.ecommerce.dto.CategoryRequest;
import com.ecommerce.entity.Category;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务
 */
@Service
public class CategoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    
    private final CategoryMapper categoryMapper;
    
    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    /**
     * 获取所有分类
     */
    public List<Category> findAll() {
        return categoryMapper.findAll();
    }
    
    /**
     * 根据ID获取分类
     */
    public Category findById(Long categoryId) {
        Category category = categoryMapper.findById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }
    
    /**
     * 创建分类
     */
    @Transactional
    public Category create(CategoryRequest request) {
        logger.info("创建分类: {}", request.getCategoryName());
        
        // 检查分类名是否重复
        if (categoryMapper.countByName(request.getCategoryName(), null) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        
        Category category = new Category();
        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        
        categoryMapper.insert(category);
        logger.info("分类创建成功: {}", category.getCategoryId());
        
        return category;
    }
    
    /**
     * 更新分类
     */
    @Transactional
    public Category update(Long categoryId, CategoryRequest request) {
        logger.info("更新分类: {}", categoryId);
        
        Category category = categoryMapper.findById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查分类名是否重复（排除自身）
        if (categoryMapper.countByName(request.getCategoryName(), categoryId) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        
        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        
        categoryMapper.update(category);
        logger.info("分类更新成功: {}", categoryId);
        
        return category;
    }
    
    /**
     * 删除分类
     */
    @Transactional
    public void delete(Long categoryId) {
        logger.info("删除分类: {}", categoryId);
        
        Category category = categoryMapper.findById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查是否有商品使用该分类
        int productCount = categoryMapper.countProductsByCategoryId(categoryId);
        if (productCount > 0) {
            throw new BusinessException("该分类下有" + productCount + "个商品，无法删除");
        }
        
        categoryMapper.deleteById(categoryId);
        logger.info("分类删除成功: {}", categoryId);
    }
}
