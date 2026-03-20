package com.controller;

import com.entity.po.Order;
import com.entity.vo.ResultVO;
import com.service.OrderService;
import com.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 订单控制器测试类
 * 用于测试订单发货时库存扣减功能（问题2修复验证）
 */
@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private OrderController orderController;

    private Order mockPaidOrder;
    private Order mockUnpaidOrder;
    private Order mockDeliveredOrder;

    @BeforeEach
    void setUp() {
        // 准备已支付订单数据
        mockPaidOrder = new Order();
        mockPaidOrder.setId(1L);
        mockPaidOrder.setOrderNo("ORDER202403200001");
        mockPaidOrder.setUserId(1L);
        mockPaidOrder.setTicketId(1L);
        mockPaidOrder.setQuantity(5); // 购买5张门票
        mockPaidOrder.setTotalAmount(new BigDecimal("500.00"));
        mockPaidOrder.setStatus("PAID"); // 已支付状态
        mockPaidOrder.setVisitDate(new Date());
        mockPaidOrder.setContactName("张三");
        mockPaidOrder.setContactPhone("13800138000");
        mockPaidOrder.setCreatedAt(new Date());
        mockPaidOrder.setUpdatedAt(new Date());

        // 准备未支付订单数据
        mockUnpaidOrder = new Order();
        mockUnpaidOrder.setId(2L);
        mockUnpaidOrder.setOrderNo("ORDER202403200002");
        mockUnpaidOrder.setUserId(1L);
        mockUnpaidOrder.setTicketId(1L);
        mockUnpaidOrder.setQuantity(3);
        mockUnpaidOrder.setTotalAmount(new BigDecimal("300.00"));
        mockUnpaidOrder.setStatus("UNPAID"); // 未支付状态
        mockUnpaidOrder.setCreatedAt(new Date());
        mockUnpaidOrder.setUpdatedAt(new Date());

        // 准备已发货订单数据
        mockDeliveredOrder = new Order();
        mockDeliveredOrder.setId(3L);
        mockDeliveredOrder.setOrderNo("ORDER202403200003");
        mockDeliveredOrder.setUserId(1L);
        mockDeliveredOrder.setTicketId(1L);
        mockDeliveredOrder.setQuantity(2);
        mockDeliveredOrder.setTotalAmount(new BigDecimal("200.00"));
        mockDeliveredOrder.setStatus("DELIVERED"); // 已发货状态
        mockDeliveredOrder.setCreatedAt(new Date());
        mockDeliveredOrder.setUpdatedAt(new Date());
    }

    @Test
    @DisplayName("测试订单发货 - 已支付订单发货成功并扣减库存")
    void testDeliveryOrder_PaidOrder_Success() {
        // Mock 订单查询 - 返回已支付订单
        when(orderService.findById(1L)).thenReturn(mockPaidOrder);

        // Mock 库存扣减 - 扣减成功
        when(ticketService.decreaseStock(1L, 5)).thenReturn(1L);

        // Mock 订单更新
        when(orderService.updateById(any(Order.class), eq(1L))).thenReturn(1L);

        // 执行测试
        Order deliveryOrder = new Order();
        deliveryOrder.setRemark("测试发货");
        ResultVO result = orderController.deliveryOrder(1L, deliveryOrder);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("订单发货成功", result.getMessage());

        // 验证库存扣减被调用
        verify(ticketService, times(1)).decreaseStock(1L, 5);
        verify(orderService, times(2)).updateById(any(Order.class), eq(1L));
    }

    @Test
    @DisplayName("测试订单发货 - 库存不足时发货失败")
    void testDeliveryOrder_InsufficientStock_Fail() {
        // Mock 订单查询 - 返回已支付订单
        when(orderService.findById(1L)).thenReturn(mockPaidOrder);

        // Mock 库存扣减 - 库存不足，扣减失败
        when(ticketService.decreaseStock(1L, 5)).thenReturn(0L);

        // 执行测试
        Order deliveryOrder = new Order();
        ResultVO result = orderController.deliveryOrder(1L, deliveryOrder);

        // 验证结果 - 应该返回错误
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("门票库存不足，发货失败", result.getMessage());

        // 验证库存扣减被调用，但订单状态没有被更新
        verify(ticketService, times(1)).decreaseStock(1L, 5);
        verify(orderService, never()).updateById(any(Order.class), any(Long.class));
    }

    @Test
    @DisplayName("测试订单发货 - 未支付订单不能发货")
    void testDeliveryOrder_UnpaidOrder_Fail() {
        // Mock 订单查询 - 返回未支付订单
        when(orderService.findById(2L)).thenReturn(mockUnpaidOrder);

        // 执行测试
        Order deliveryOrder = new Order();
        ResultVO result = orderController.deliveryOrder(2L, deliveryOrder);

        // 验证结果 - 应该返回错误
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("只有已支付的订单才能发货", result.getMessage());

        // 验证库存扣减没有被调用
        verify(ticketService, never()).decreaseStock(any(Long.class), any(Integer.class));
        verify(orderService, never()).updateById(any(Order.class), any(Long.class));
    }

    @Test
    @DisplayName("测试订单发货 - 已发货订单不能再次发货")
    void testDeliveryOrder_AlreadyDelivered_Fail() {
        // Mock 订单查询 - 返回已发货订单
        when(orderService.findById(3L)).thenReturn(mockDeliveredOrder);

        // 执行测试
        Order deliveryOrder = new Order();
        ResultVO result = orderController.deliveryOrder(3L, deliveryOrder);

        // 验证结果 - 应该返回错误
        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("只有已支付的订单才能发货", result.getMessage());

        // 验证库存扣减没有被调用
        verify(ticketService, never()).decreaseStock(any(Long.class), any(Integer.class));
    }

    @Test
    @DisplayName("测试订单发货 - 订单不存在")
    void testDeliveryOrder_OrderNotFound_Fail() {
        // Mock 订单查询 - 返回null
        when(orderService.findById(999L)).thenReturn(null);

        // 执行测试
        Order deliveryOrder = new Order();
        ResultVO result = orderController.deliveryOrder(999L, deliveryOrder);

        // 验证结果
        assertNotNull(result);
        assertEquals(404, result.getCode());
        assertEquals("订单不存在", result.getMessage());

        // 验证库存扣减没有被调用
        verify(ticketService, never()).decreaseStock(any(Long.class), any(Integer.class));
    }

    @Test
    @DisplayName("测试订单发货 - 验证库存扣减参数正确传递")
    void testDeliveryOrder_VerifyStockDecreaseParameters() {
        // 修改订单数量为10
        mockPaidOrder.setQuantity(10);
        mockPaidOrder.setTicketId(5L);

        // Mock
        when(orderService.findById(1L)).thenReturn(mockPaidOrder);
        when(ticketService.decreaseStock(5L, 10)).thenReturn(1L);
        when(orderService.updateById(any(Order.class), eq(1L))).thenReturn(1L);

        // 执行测试
        Order deliveryOrder = new Order();
        orderController.deliveryOrder(1L, deliveryOrder);

        // 验证库存扣减参数正确
        verify(ticketService).decreaseStock(eq(5L), eq(10));
    }

    @Test
    @DisplayName("测试订单发货 - 大量库存扣减")
    void testDeliveryOrder_LargeQuantity_Success() {
        // 设置大数量
        mockPaidOrder.setQuantity(1000);

        // Mock
        when(orderService.findById(1L)).thenReturn(mockPaidOrder);
        when(ticketService.decreaseStock(1L, 1000)).thenReturn(1L);
        when(orderService.updateById(any(Order.class), eq(1L))).thenReturn(1L);

        // 执行测试
        Order deliveryOrder = new Order();
        ResultVO result = orderController.deliveryOrder(1L, deliveryOrder);

        // 验证结果
        assertEquals(200, result.getCode());
        verify(ticketService).decreaseStock(1L, 1000);
    }
}
