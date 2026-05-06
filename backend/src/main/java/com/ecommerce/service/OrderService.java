package com.ecommerce.service;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.PageResult;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 订单服务
 */
@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    
    public OrderService(OrderMapper orderMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
    }
    
    /**
     * 分页查询订单
     */
    public PageResult<Order> findByPage(String keyword, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Order> orders = orderMapper.findByPage(keyword, status, offset, size);
        long total = orderMapper.count(keyword, status);
        return new PageResult<>(orders, total, page, size);
    }
    
    /**
     * 根据ID获取订单详情
     */
    public Order findById(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        order.setOrderItems(orderMapper.findOrderItemsByOrderId(orderId));
        return order;
    }
    
    /**
     * 创建订单
     */
    @Transactional
    public Order create(OrderRequest request) {
        logger.info("创建订单: 客户={}", request.getCustomerName());
        
        // 生成订单号
        String orderNo = "ORD" + LocalDateTime.now().format(ORDER_NO_FORMAT) + 
                         String.format("%04d", new Random().nextInt(10000));
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        
        // 验证商品并计算总价
        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productMapper.findById(itemReq.getProductId());
            if (product == null) {
                throw new BusinessException("商品不存在: ID=" + itemReq.getProductId());
            }
            if (product.getStatus() != 1) {
                throw new BusinessException("商品「" + product.getProductName() + "」已下架");
            }
            if (product.getStock() < itemReq.getQuantity()) {
                throw new BusinessException("商品「" + product.getProductName() + "」库存不足，当前库存: " + product.getStock());
            }
            
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            
            OrderItem item = new OrderItem();
            item.setProductId(product.getProductId());
            item.setProductName(product.getProductName());
            item.setProductPrice(product.getPrice());
            item.setQuantity(itemReq.getQuantity());
            item.setSubtotal(subtotal);
            orderItems.add(item);
            
            // 扣减库存
            productMapper.updateStock(product.getProductId(), itemReq.getQuantity());
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setShippingAddress(request.getShippingAddress());
        order.setTotalAmount(totalAmount);
        order.setStatus(0);  // 待支付
        order.setRemark(request.getRemark());
        
        orderMapper.insert(order);
        
        // 创建订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getOrderId());
            orderMapper.insertOrderItem(item);
        }
        
        logger.info("订单创建成功: {}", orderNo);
        return findById(order.getOrderId());
    }
    
    /**
     * 更新订单状态
     */
    @Transactional
    public void updateStatus(Long orderId, Integer status) {
        logger.info("更新订单状态: {} -> {}", orderId, status);
        
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 验证状态流转
        validateStatusTransition(order.getStatus(), status);
        
        // 如果取消订单，恢复库存
        if (status == 4 && order.getStatus() != 4) {
            List<OrderItem> items = orderMapper.findOrderItemsByOrderId(orderId);
            for (OrderItem item : items) {
                productMapper.updateStock(item.getProductId(), -item.getQuantity());
            }
        }
        
        orderMapper.updateStatus(orderId, status);
        logger.info("订单状态更新成功: {} -> {}", orderId, getStatusName(status));
    }
    
    /**
     * 验证状态流转
     */
    private void validateStatusTransition(Integer currentStatus, Integer newStatus) {
        // 已完成和已取消的订单不能再修改
        if (currentStatus == 3 || currentStatus == 4) {
            throw new BusinessException("该订单已" + getStatusName(currentStatus) + "，无法修改状态");
        }
        
        // 验证合法的状态流转
        Set<Integer> validTransitions = switch (currentStatus) {
            case 0 -> Set.of(1, 4);  // 待支付 -> 待发货 或 已取消
            case 1 -> Set.of(2, 4);  // 待发货 -> 已发货 或 已取消
            case 2 -> Set.of(3);     // 已发货 -> 已完成
            default -> Set.of();
        };
        
        if (!validTransitions.contains(newStatus)) {
            throw new BusinessException("不支持从「" + getStatusName(currentStatus) + 
                                       "」变更为「" + getStatusName(newStatus) + "」");
        }
    }
    
    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "待发货";
            case 2 -> "已发货";
            case 3 -> "已完成";
            case 4 -> "已取消";
            default -> "未知";
        };
    }
    
    /**
     * 删除订单
     */
    @Transactional
    public void delete(Long orderId) {
        logger.info("删除订单: {}", orderId);
        
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 只有已取消的订单可以删除
        if (order.getStatus() != 4) {
            throw new BusinessException("只能删除已取消的订单");
        }
        
        orderMapper.deleteOrderItemsByOrderId(orderId);
        orderMapper.deleteById(orderId);
        logger.info("订单删除成功: {}", orderId);
    }
    
    /**
     * 获取订单统计
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Map<String, Object>> statusCounts = orderMapper.countByStatus();
        Map<Integer, Long> countMap = new HashMap<>();
        for (Map<String, Object> sc : statusCounts) {
            Integer status = ((Number) sc.get("status")).intValue();
            Long count = ((Number) sc.get("count")).longValue();
            countMap.put(status, count);
        }
        
        stats.put("pendingPayment", countMap.getOrDefault(0, 0L));
        stats.put("pendingShipment", countMap.getOrDefault(1, 0L));
        stats.put("shipped", countMap.getOrDefault(2, 0L));
        stats.put("completed", countMap.getOrDefault(3, 0L));
        stats.put("cancelled", countMap.getOrDefault(4, 0L));
        stats.put("totalAmount", orderMapper.sumTotalAmount());
        
        return stats;
    }
}
