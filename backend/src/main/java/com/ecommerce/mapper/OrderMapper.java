package com.ecommerce.mapper;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 分页查询订单列表
     */
    List<Order> findByPage(@Param("keyword") String keyword,
                           @Param("status") Integer status,
                           @Param("offset") int offset,
                           @Param("size") int size);
    
    /**
     * 查询订单总数
     */
    long count(@Param("keyword") String keyword, @Param("status") Integer status);
    
    /**
     * 根据ID查询订单
     */
    Order findById(@Param("orderId") Long orderId);
    
    /**
     * 根据订单号查询订单
     */
    Order findByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 插入订单
     */
    int insert(Order order);
    
    /**
     * 更新订单
     */
    int update(Order order);
    
    /**
     * 更新订单状态
     */
    int updateStatus(@Param("orderId") Long orderId, @Param("status") Integer status);
    
    /**
     * 删除订单
     */
    int deleteById(@Param("orderId") Long orderId);
    
    /**
     * 插入订单明细
     */
    int insertOrderItem(OrderItem item);
    
    /**
     * 查询订单明细
     */
    List<OrderItem> findOrderItemsByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 删除订单明细
     */
    int deleteOrderItemsByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 统计各状态订单数量
     */
    List<java.util.Map<String, Object>> countByStatus();
    
    /**
     * 统计订单总金额
     */
    java.math.BigDecimal sumTotalAmount();
}
