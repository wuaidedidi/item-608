package com.ecommerce.mapper;

import com.ecommerce.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品Mapper接口
 */
@Mapper
public interface ProductMapper {
    
    /**
     * 分页查询商品列表
     */
    List<Product> findByPage(@Param("keyword") String keyword, 
                             @Param("categoryId") Long categoryId,
                             @Param("status") Integer status,
                             @Param("offset") int offset, 
                             @Param("size") int size);
    
    /**
     * 查询商品总数
     */
    long count(@Param("keyword") String keyword, 
               @Param("categoryId") Long categoryId,
               @Param("status") Integer status);
    
    /**
     * 根据ID查询商品
     */
    Product findById(@Param("productId") Long productId);
    
    /**
     * 插入商品
     */
    int insert(Product product);
    
    /**
     * 更新商品
     */
    int update(Product product);
    
    /**
     * 删除商品
     */
    int deleteById(@Param("productId") Long productId);
    
    /**
     * 批量删除商品
     */
    int deleteByIds(@Param("ids") List<Long> ids);
    
    /**
     * 更新商品状态
     */
    int updateStatus(@Param("productId") Long productId, @Param("status") Integer status);
    
    /**
     * 更新商品库存
     */
    int updateStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 检查商品是否有关联订单
     */
    int countOrdersByProductId(@Param("productId") Long productId);
}
