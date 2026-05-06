package com.ecommerce.service;

import com.ecommerce.dto.PageResult;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.CategoryMapper;
import com.ecommerce.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品服务
 */
@Service
public class ProductService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    
    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }
    
    /**
     * 分页查询商品
     */
    public PageResult<Product> findByPage(String keyword, Long categoryId, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Product> products = productMapper.findByPage(keyword, categoryId, status, offset, size);
        long total = productMapper.count(keyword, categoryId, status);
        return new PageResult<>(products, total, page, size);
    }
    
    /**
     * 根据ID获取商品
     */
    public Product findById(Long productId) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }
    
    /**
     * 创建商品
     */
    @Transactional
    public Product create(ProductRequest request) {
        logger.info("创建商品: {}", request.getProductName());
        
        // 验证分类是否存在
        if (categoryMapper.findById(request.getCategoryId()) == null) {
            throw new BusinessException("所选分类不存在");
        }
        
        Product product = new Product();
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategoryId(request.getCategoryId());
        product.setCoverImage(request.getCoverImage());
        product.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        
        productMapper.insert(product);
        logger.info("商品创建成功: {}", product.getProductId());
        
        return productMapper.findById(product.getProductId());
    }
    
    /**
     * 更新商品
     */
    @Transactional
    public Product update(Long productId, ProductRequest request) {
        logger.info("更新商品: {}", productId);
        
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 验证分类是否存在
        if (categoryMapper.findById(request.getCategoryId()) == null) {
            throw new BusinessException("所选分类不存在");
        }
        
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategoryId(request.getCategoryId());
        product.setCoverImage(request.getCoverImage());
        product.setStatus(request.getStatus());
        
        productMapper.update(product);
        logger.info("商品更新成功: {}", productId);
        
        return productMapper.findById(productId);
    }
    
    /**
     * 删除商品
     */
    @Transactional
    public void delete(Long productId) {
        logger.info("删除商品: {}", productId);
        
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 检查是否有订单关联
        int orderCount = productMapper.countOrdersByProductId(productId);
        if (orderCount > 0) {
            throw new BusinessException("该商品已有" + orderCount + "条订单记录，无法删除");
        }
        
        productMapper.deleteById(productId);
        logger.info("商品删除成功: {}", productId);
    }
    
    /**
     * 批量删除商品
     */
    @Transactional
    public void batchDelete(List<Long> ids) {
        logger.info("批量删除商品: {}", ids);
        
        for (Long id : ids) {
            int orderCount = productMapper.countOrdersByProductId(id);
            if (orderCount > 0) {
                Product product = productMapper.findById(id);
                String name = product != null ? product.getProductName() : String.valueOf(id);
                throw new BusinessException("商品「" + name + "」已有订单记录，无法删除");
            }
        }
        
        productMapper.deleteByIds(ids);
        logger.info("批量删除商品成功，共{}个", ids.size());
    }
    
    /**
     * 更新商品状态（上下架）
     */
    @Transactional
    public void updateStatus(Long productId, Integer status) {
        logger.info("更新商品状态: {} -> {}", productId, status);
        
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        productMapper.updateStatus(productId, status);
        logger.info("商品状态更新成功: {} -> {}", productId, status == 1 ? "上架" : "下架");
    }
}
