package com.example.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.order.entity.Order;
import com.example.order.mapper.OrderMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 订单接口集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderMapper orderMapper;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        // 创建测试订单
        testOrder = new Order();
        testOrder.setOrderNo("TEST202401010001");
        testOrder.setUserId(1001L);
        testOrder.setTotalAmount(new BigDecimal("599.00"));
        testOrder.setPayAmount(new BigDecimal("579.00"));
        testOrder.setFreightAmount(new BigDecimal("10.00"));
        testOrder.setDiscountAmount(new BigDecimal("30.00"));
        testOrder.setStatus(0);
        testOrder.setReceiverName("测试用户");
        testOrder.setReceiverPhone("13800138000");
        testOrder.setReceiverAddress("测试地址");
        
        orderMapper.insert(testOrder);
    }

    @Test
    void testCreateOrder() throws Exception {
        Order newOrder = new Order();
        newOrder.setUserId(1002L);
        newOrder.setTotalAmount(new BigDecimal("299.00"));
        newOrder.setPayAmount(new BigDecimal("299.00"));
        newOrder.setFreightAmount(BigDecimal.ZERO);
        newOrder.setDiscountAmount(BigDecimal.ZERO);
        newOrder.setReceiverName("新用户");
        newOrder.setReceiverPhone("13900139000");
        newOrder.setReceiverAddress("新地址");

        MvcResult result = mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newOrder)))
                .andReturn();
        
        System.out.println("创建订单响应：" + result.getResponse().getContentAsString());
        
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("订单创建成功"))
                .andExpect(jsonPath("$.data.orderNo").exists());
    }

    @Test
    void testGetOrderById() throws Exception {
        MvcResult result = mockMvc.perform(get("/orders/{id}", testOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(testOrder.getId()))
                .andReturn();
        
        System.out.println("查询订单响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testGetOrderByOrderNo() throws Exception {
        MvcResult result = mockMvc.perform(get("/orders/no/{orderNo}", testOrder.getOrderNo()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value(testOrder.getOrderNo()))
                .andReturn();
        
        System.out.println("根据订单编号查询响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testGetOrderPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/orders/page")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andReturn();
        
        System.out.println("分页查询响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testUpdateOrder() throws Exception {
        testOrder.setReceiverName("更新后的用户");
        testOrder.setRemark("更新备注");

        MvcResult result = mockMvc.perform(put("/orders/{id}", testOrder.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("订单更新成功"))
                .andReturn();
        
        System.out.println("更新订单响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testUpdateOrderStatus() throws Exception {
        MvcResult result = mockMvc.perform(put("/orders/{id}/status", testOrder.getId())
                .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("订单状态更新成功"))
                .andReturn();
        
        System.out.println("更新订单状态响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testCancelOrder() throws Exception {
        MvcResult result = mockMvc.perform(put("/orders/{id}/cancel", testOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("订单取消成功"))
                .andReturn();
        
        System.out.println("取消订单响应：" + result.getResponse().getContentAsString());
    }

    @Test
    void testDeleteOrder() throws Exception {
        MvcResult result = mockMvc.perform(delete("/orders/{id}", testOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("订单删除成功"))
                .andReturn();
        
        System.out.println("删除订单响应：" + result.getResponse().getContentAsString());
    }
}