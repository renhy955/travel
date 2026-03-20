package com.controller;

import com.entity.po.Order;
import com.entity.po.Ticket;
import com.entity.vo.ResultVO;
import com.service.OrderService;
import com.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 订单发货功能测试 - 验证发货时门票库存扣减
 */
public class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private OrderController orderController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试：订单发货时正常扣减库存
     */
    @Test
    void testDeliveryOrder_ShouldDecreaseStock() {
        // 1. 准备测试数据
        Long orderId = 1L;
        Long ticketId = 100L;
        int orderQuantity = 2;
        int initialStock = 100;

        // 模拟已支付的订单
        Order paidOrder = new Order();
        paidOrder.setId(orderId);
        paidOrder.setTicketId(ticketId);
        paidOrder.setQuantity(orderQuantity);
        paidOrder.setStatus("PAID");  // 已支付状态

        // 模拟门票（库存100）
        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setStock(initialStock);
        ticket.setPrice(new BigDecimal("100"));

        // 2. Mock服务响应
        when(orderService.findById(orderId)).thenReturn(paidOrder);
        when(ticketService.findById(ticketId)).thenReturn(ticket);
        when(ticketService.updateById(any(Ticket.class), eq(ticketId))).thenReturn(1L);
        when(orderService.updateById(any(Order.class), eq(orderId))).thenReturn(1L);

        // 3. 执行发货操作
        Order param = new Order();
        param.setRemark("发货备注");
        ResultVO result = orderController.deliveryOrder(orderId, param);

        // 4. 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode(), "发货应成功");
        assertTrue(result.getMessage().contains("成功"));

        // 5. 验证库存扣减：验证ticketService.updateById被调用，且库存正确扣减（100-2=98）
        verify(ticketService, times(1)).updateById(argThat(updatedTicket -> {
            assertEquals(98, updatedTicket.getStock(), "库存应从100扣减到98");
            return true;
        }), eq(ticketId));

        // 6. 验证订单状态更新为已发货
        verify(orderService, times(1)).updateById(argThat(updatedOrder -> {
            assertEquals("DELIVERED", updatedOrder.getStatus(), "订单状态应更新为已发货");
            return true;
        }), eq(orderId));
    }

    /**
     * 测试：订单发货时库存不足
     */
    @Test
    void testDeliveryOrder_InsufficientStock_ShouldFail() {
        // 1. 准备测试数据：库存只有1，但订单购买了2张
        Long orderId = 2L;
        Long ticketId = 200L;

        Order paidOrder = new Order();
        paidOrder.setId(orderId);
        paidOrder.setTicketId(ticketId);
        paidOrder.setQuantity(2);  // 购买2张
        paidOrder.setStatus("PAID");

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setStock(1);  // 库存只有1

        // 2. Mock服务响应
        when(orderService.findById(orderId)).thenReturn(paidOrder);
        when(ticketService.findById(ticketId)).thenReturn(ticket);

        // 3. 执行发货操作
        Order param = new Order();
        ResultVO result = orderController.deliveryOrder(orderId, param);

        // 4. 验证：库存不足应失败
        assertNotNull(result);
        assertEquals(400, result.getCode(), "库存不足应返回错误");
        assertTrue(result.getMessage().contains("库存不足"));

        // 5. 验证：ticketService和orderService的update方法都不应被调用
        verify(ticketService, never()).updateById(any(Ticket.class), anyLong());
        verify(orderService, never()).updateById(any(Order.class), anyLong());
    }

    /**
     * 测试：非已支付订单不能发货
     */
    @Test
    void testDeliveryOrder_NotPaidOrder_ShouldFail() {
        // 1. 准备测试数据：未支付订单
        Long orderId = 3L;

        Order unpaidOrder = new Order();
        unpaidOrder.setId(orderId);
        unpaidOrder.setStatus("UNPAID");  // 未支付状态

        // 2. Mock服务响应
        when(orderService.findById(orderId)).thenReturn(unpaidOrder);

        // 3. 执行发货操作
        Order param = new Order();
        ResultVO result = orderController.deliveryOrder(orderId, param);

        // 4. 验证：未支付订单不能发货
        assertNotNull(result);
        assertEquals(400, result.getCode(), "未支付订单不能发货");
        assertTrue(result.getMessage().contains("已支付"));

        // 5. 验证：ticketService不应被调用
        verify(ticketService, never()).findById(anyLong());
    }

    /**
     * 测试：订单不存在
     */
    @Test
    void testDeliveryOrder_OrderNotFound_ShouldFail() {
        // 1. Mock服务响应：订单不存在
        when(orderService.findById(anyLong())).thenReturn(null);

        // 2. 执行发货操作
        Order param = new Order();
        ResultVO result = orderController.deliveryOrder(999L, param);

        // 3. 验证
        assertNotNull(result);
        assertEquals(404, result.getCode(), "订单不存在应返回404");
        assertTrue(result.getMessage().contains("不存在"));
    }

    /**
     * 测试：关联门票不存在
     */
    @Test
    void testDeliveryOrder_TicketNotFound_ShouldFail() {
        // 1. 准备测试数据
        Long orderId = 4L;
        Long ticketId = 9999L;

        Order paidOrder = new Order();
        paidOrder.setId(orderId);
        paidOrder.setTicketId(ticketId);
        paidOrder.setQuantity(1);
        paidOrder.setStatus("PAID");

        // 2. Mock服务响应：订单存在但门票不存在
        when(orderService.findById(orderId)).thenReturn(paidOrder);
        when(ticketService.findById(ticketId)).thenReturn(null);  // 门票不存在

        // 3. 执行发货操作
        Order param = new Order();
        ResultVO result = orderController.deliveryOrder(orderId, param);

        // 4. 验证
        assertNotNull(result);
        assertEquals(404, result.getCode(), "门票不存在应返回404");
        assertTrue(result.getMessage().contains("门票不存在"));
    }

    /**
     * 测试：库存为null时的处理
     */
    @Test
    void testDeliveryOrder_StockIsNull_ShouldFail() {
        // 1. 准备测试数据：库存为null
        Long orderId = 5L;
        Long ticketId = 500L;

        Order paidOrder = new Order();
        paidOrder.setId(orderId);
        paidOrder.setTicketId(ticketId);
        paidOrder.setQuantity(1);
        paidOrder.setStatus("PAID");

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setStock(null);  // 库存为null

        // 2. Mock服务响应
        when(orderService.findById(orderId)).thenReturn(paidOrder);
        when(ticketService.findById(ticketId)).thenReturn(ticket);

        // 3. 执行发货操作
        Order param = new Order();
        ResultVO result = orderController.deliveryOrder(orderId, param);

        // 4. 验证
        assertNotNull(result);
        assertEquals(400, result.getCode(), "库存为null应返回错误");
        assertTrue(result.getMessage().contains("库存不足"));
    }

    /**
     * 测试：验证订单状态更新时间
     */
    @Test
    void testDeliveryOrder_ShouldUpdateOrderStatusAndTime() {
        // 1. 准备测试数据
        Long orderId = 6L;
        Long ticketId = 600L;
        Date beforeTest = new Date();

        Order paidOrder = new Order();
        paidOrder.setId(orderId);
        paidOrder.setTicketId(ticketId);
        paidOrder.setQuantity(1);
        paidOrder.setStatus("PAID");
        paidOrder.setUpdatedAt(beforeTest);

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setStock(100);

        // 2. Mock服务响应
        when(orderService.findById(orderId)).thenReturn(paidOrder);
        when(ticketService.findById(ticketId)).thenReturn(ticket);
        when(ticketService.updateById(any(Ticket.class), eq(ticketId))).thenReturn(1L);
        when(orderService.updateById(any(Order.class), eq(orderId))).thenReturn(1L);

        // 3. 执行发货操作
        Order param = new Order();
        param.setRemark("测试发货");
        orderController.deliveryOrder(orderId, param);

        // 4. 验证：订单状态和更新时间正确设置
        verify(orderService, times(1)).updateById(argThat(updatedOrder -> {
            assertEquals("DELIVERED", updatedOrder.getStatus(), "状态应设置为已发货");
            assertEquals("测试发货", updatedOrder.getRemark(), "备注应正确设置");
            assertNotNull(updatedOrder.getUpdatedAt(), "更新时间应设置");
            assertTrue(updatedOrder.getUpdatedAt().getTime() >= beforeTest.getTime(), "更新时间应晚于测试前时间");
            return true;
        }), eq(orderId));

        // 5. 验证：门票更新时间正确设置
        verify(ticketService, times(1)).updateById(argThat(updatedTicket -> {
            assertNotNull(updatedTicket.getUpdatedAt(), "门票更新时间应设置");
            return true;
        }), eq(ticketId));
    }
}
