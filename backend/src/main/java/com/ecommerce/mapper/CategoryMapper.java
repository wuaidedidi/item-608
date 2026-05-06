package com.ecommerce.mapper;

import com.ecommerce.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类Mapper接口
 */
@Mapper
public interface CategoryMapper {
    
    /**
     * 查询所有分类
     */
    List<Category> findAll();
    
    /**
     * 根据ID查询分类
     */
    Category findById(@Param("categoryId") Long categoryId);
    
    /**
     * 插入分类
     */
    int insert(Category category);
    
    /**
     * 更新分类
     */
    int update(Category category);
    
    /**
     * 删除分类
     */
    int deleteById(@Param("categoryId") Long categoryId);
    
    /**
     * 检查分类名是否存在
     */
    int countByName(@Param("categoryName") String categoryName, @Param("excludeId") Long excludeId);
    
    /**
     * 检查分类下是否有商品
     */
    int countProductsByCategoryId(@Param("categoryId") Long categoryId);
}
