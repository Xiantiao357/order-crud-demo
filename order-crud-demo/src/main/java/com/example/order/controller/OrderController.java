package com.example.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.order.common.Result;
import com.example.order.entity.Order;
import com.example.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody Order order) {
        log.info("创建订单请求：{}", order);
        Order createdOrder = orderService.createOrder(order);
        return Result.success("订单创建成功", createdOrder);
    }

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable @NotNull(message = "订单ID不能为空") Long id) {
        log.info("查询订单，ID：{}", id);
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 根据订单编号查询订单
     */
    @GetMapping("/no/{orderNo}")
    public Result<Order> getOrderByOrderNo(@PathVariable @NotNull(message = "订单编号不能为空") String orderNo) {
        log.info("查询订单，订单编号：{}", orderNo);
        Order order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 分页查询订单列表
     */
    @GetMapping("/page")
    public Result<Page<Order>> getOrderPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        log.info("分页查询订单，页码：{}，每页数量：{}，用户ID：{}，状态：{}", pageNum, pageSize, userId, status);
        Page<Order> page = orderService.getOrderByPage(pageNum, pageSize, userId, status);
        return Result.success(page);
    }

    /**
     * 更新订单
     */
    @PutMapping("/{id}")
    public Result<Order> updateOrder(
            @PathVariable @NotNull(message = "订单ID不能为空") Long id,
            @Valid @RequestBody Order order) {
        log.info("更新订单，ID：{}，订单信息：{}", id, order);
        Order existingOrder = orderService.getById(id);
        if (existingOrder == null) {
            return Result.error("订单不存在");
        }
        
        order.setId(id);
        order.setOrderNo(existingOrder.getOrderNo()); // 订单编号不可修改
        boolean success = orderService.updateById(order);
        
        if (success) {
            return Result.success("订单更新成功", orderService.getById(id));
        }
        return Result.error("订单更新失败");
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateOrderStatus(
            @PathVariable @NotNull(message = "订单ID不能为空") Long id,
            @RequestParam @NotNull(message = "订单状态不能为空") Integer status) {
        log.info("更新订单状态，ID：{}，状态：{}", id, status);
        boolean success = orderService.updateOrderStatus(id, status);
        if (success) {
            return Result.success("订单状态更新成功", null);
        }
        return Result.error("订单状态更新失败");
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable @NotNull(message = "订单ID不能为空") Long id) {
        log.info("取消订单，ID：{}", id);
        boolean success = orderService.cancelOrder(id);
        if (success) {
            return Result.success("订单取消成功", null);
        }
        return Result.error("订单取消失败");
    }

    /**
     * 删除订单（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable @NotNull(message = "订单ID不能为空") Long id) {
        log.info("删除订单，ID：{}", id);
        boolean success = orderService.deleteOrder(id);
        if (success) {
            return Result.success("订单删除成功", null);
        }
        return Result.error("订单删除失败");
    }
}