package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.PageResult;
import com.ecommerce.entity.Order;
import com.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * 分页查询订单
     */
    @GetMapping
    public ApiResponse<PageResult<Order>> findByPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Order> result = orderService.findByPage(keyword, status, page, size);
        return ApiResponse.success(result);
    }
    
    /**
     * 根据ID获取订单详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Order> findById(@PathVariable("id") Long orderId) {
        return ApiResponse.success(orderService.findById(orderId));
    }
    
    /**
     * 创建订单
     */
    @PostMapping
    public ApiResponse<Order> create(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.create(request);
        return ApiResponse.success("订单创建成功", order);
    }
    
    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable("id") Long orderId,
                                          @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return ApiResponse.badRequest("状态值不能为空");
        }
        orderService.updateStatus(orderId, status);
        return ApiResponse.success("订单状态更新成功");
    }
    
    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long orderId) {
        orderService.delete(orderId);
        return ApiResponse.success("订单删除成功");
    }
    
    /**
     * 获取订单统计
     */
    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getStatistics() {
        return ApiResponse.success(orderService.getStatistics());
    }
}
