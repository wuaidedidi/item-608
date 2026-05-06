package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.PageResult;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    /**
     * 分页查询商品
     */
    @GetMapping
    public ApiResponse<PageResult<Product>> findByPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Product> result = productService.findByPage(keyword, categoryId, status, page, size);
        return ApiResponse.success(result);
    }
    
    /**
     * 根据ID获取商品
     */
    @GetMapping("/{id}")
    public ApiResponse<Product> findById(@PathVariable("id") Long productId) {
        return ApiResponse.success(productService.findById(productId));
    }
    
    /**
     * 创建商品
     */
    @PostMapping
    public ApiResponse<Product> create(@Valid @RequestBody ProductRequest request) {
        Product product = productService.create(request);
        return ApiResponse.success("商品创建成功", product);
    }
    
    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public ApiResponse<Product> update(@PathVariable("id") Long productId,
                                       @Valid @RequestBody ProductRequest request) {
        Product product = productService.update(productId, request);
        return ApiResponse.success("商品更新成功", product);
    }
    
    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long productId) {
        productService.delete(productId);
        return ApiResponse.success("商品删除成功");
    }
    
    /**
     * 批量删除商品
     */
    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDelete(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) {
            return ApiResponse.badRequest("请选择要删除的商品");
        }
        productService.batchDelete(ids);
        return ApiResponse.success("批量删除成功");
    }
    
    /**
     * 更新商品状态（上下架）
     */
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable("id") Long productId,
                                          @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return ApiResponse.badRequest("状态值无效");
        }
        productService.updateStatus(productId, status);
        return ApiResponse.success(status == 1 ? "商品已上架" : "商品已下架");
    }
}
