package com.example.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.entity.Order;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Order order);

    /**
     * 根据订单编号查询订单
     */
    Order getOrderByOrderNo(String orderNo);

    /**
     * 分页查询订单列表
     */
    Page<Order> getOrderByPage(Integer pageNum, Integer pageSize, Long userId, Integer status);

    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId, Integer status);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId);

    /**
     * 删除订单（逻辑删除）
     */
    boolean deleteOrder(Long orderId);
}