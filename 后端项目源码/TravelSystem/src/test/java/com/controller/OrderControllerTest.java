package com.controller;

import com.entity.po.Order;
import com.entity.po.Ticket;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 订单控制器测试类
 * 测试问题2修复：订单发货时门票库存扣减
 */
@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private OrderController orderController;

    private Order mockOrder;
    private Ticket mockTicket;

    @BeforeEach
    void setUp() {
        mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setOrderNo("ORD202501010001");
        mockOrder.setUserId(100L);
        mockOrder.setTicketId(10L);
        mockOrder.setQuantity(2);
        mockOrder.setTotalAmount(new BigDecimal("200.00"));
        mockOrder.setStatus("PAID");
        mockOrder.setContactName("测试用户");
        mockOrder.setContactPhone("13800138000");

        mockTicket = new Ticket();
        mockTicket.setId(10L);
        mockTicket.setAttractionId(1L);
        mockTicket.setTicketType("成人票");
        mockTicket.setPrice(new BigDecimal("100.00"));
        mockTicket.setStock(50);
    }

    @Test
    @DisplayName("订单发货成功 - 应正确扣减门票库存")
    void testDeliveryOrder_Success_ShouldDecreaseTicketStock() {
        Order orderUpdate = new Order();
        orderUpdate.setRemark("已发货");

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(mockTicket);
        when(ticketService.updateById(any(Ticket.class), anyLong())).thenReturn(1L);
        when(orderService.updateById(any(Order.class), anyLong())).thenReturn(1L);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(200, result.getCode(), "状态码应为200");
        assertEquals("订单发货成功", result.getMessage(), "消息应为'订单发货成功'");

        verify(ticketService, times(1)).findById(10L);
        verify(ticketService, times(1)).updateById(argThat(ticket -> {
            assertEquals(48, ticket.getStock(), "库存应从50减少到48");
            assertNotNull(ticket.getUpdatedAt(), "更新时间不应为空");
            return true;
        }), eq(10L));

        verify(orderService, times(1)).updateById(argThat(order -> {
            assertEquals("DELIVERED", order.getStatus(), "订单状态应为DELIVERED");
            return true;
        }), eq(1L));
    }

    @Test
    @DisplayName("订单发货失败 - 订单不存在")
    void testDeliveryOrder_OrderNotFound_ShouldReturnError() {
        Order orderUpdate = new Order();

        when(orderService.findById(999L)).thenReturn(null);

        ResultVO result = orderController.deliveryOrder(999L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(404, result.getCode(), "状态码应为404");
        assertEquals("订单不存在", result.getMessage(), "消息应为'订单不存在'");

        verify(ticketService, never()).findById(anyLong());
        verify(ticketService, never()).updateById(any(), anyLong());
    }

    @Test
    @DisplayName("订单发货失败 - 订单状态不是已支付")
    void testDeliveryOrder_OrderNotPaid_ShouldReturnError() {
        mockOrder.setStatus("UNPAID");
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(400, result.getCode(), "状态码应为400");
        assertEquals("只有已支付的订单才能发货", result.getMessage());

        verify(ticketService, never()).findById(anyLong());
        verify(ticketService, never()).updateById(any(), anyLong());
    }

    @Test
    @DisplayName("订单发货失败 - 门票不存在")
    void testDeliveryOrder_TicketNotFound_ShouldReturnError() {
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(null);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(404, result.getCode(), "状态码应为404");
        assertEquals("门票不存在", result.getMessage());

        verify(ticketService, times(1)).findById(10L);
        verify(ticketService, never()).updateById(any(), anyLong());
        verify(orderService, never()).updateById(any(), anyLong());
    }

    @Test
    @DisplayName("订单发货失败 - 门票库存不足")
    void testDeliveryOrder_InsufficientStock_ShouldReturnError() {
        mockTicket.setStock(1);
        mockOrder.setQuantity(5);
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(mockTicket);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(400, result.getCode(), "状态码应为400");
        assertTrue(result.getMessage().contains("门票库存不足"), "消息应包含'门票库存不足'");
        assertTrue(result.getMessage().contains("当前库存：1"), "消息应包含当前库存");
        assertTrue(result.getMessage().contains("需要数量：5"), "消息应包含需要数量");

        verify(ticketService, never()).updateById(any(), anyLong());
        verify(orderService, never()).updateById(any(), anyLong());
    }

    @Test
    @DisplayName("订单发货成功 - 库存刚好够用")
    void testDeliveryOrder_ExactStock_ShouldSucceed() {
        mockTicket.setStock(2);
        mockOrder.setQuantity(2);
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(mockTicket);
        when(ticketService.updateById(any(Ticket.class), anyLong())).thenReturn(1L);
        when(orderService.updateById(any(Order.class), anyLong())).thenReturn(1L);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertNotNull(result, "返回结果不应为空");
        assertEquals(200, result.getCode(), "状态码应为200");

        verify(ticketService, times(1)).updateById(argThat(ticket -> {
            assertEquals(0, ticket.getStock(), "库存应减少到0");
            return true;
        }), eq(10L));
    }

    @Test
    @DisplayName("订单发货成功 - 购买数量为1时库存正确扣减")
    void testDeliveryOrder_QuantityOne_ShouldDecreaseByOne() {
        mockOrder.setQuantity(1);
        mockTicket.setStock(100);
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(mockTicket);
        when(ticketService.updateById(any(Ticket.class), anyLong())).thenReturn(1L);
        when(orderService.updateById(any(Order.class), anyLong())).thenReturn(1L);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertEquals(200, result.getCode());

        verify(ticketService, times(1)).updateById(argThat(ticket -> {
            assertEquals(99, ticket.getStock(), "库存应从100减少到99");
            return true;
        }), eq(10L));
    }

    @Test
    @DisplayName("订单发货成功 - 大数量订单库存正确扣减")
    void testDeliveryOrder_LargeQuantity_ShouldDecreaseCorrectly() {
        mockOrder.setQuantity(10);
        mockTicket.setStock(100);
        Order orderUpdate = new Order();

        when(orderService.findById(1L)).thenReturn(mockOrder);
        when(ticketService.findById(10L)).thenReturn(mockTicket);
        when(ticketService.updateById(any(Ticket.class), anyLong())).thenReturn(1L);
        when(orderService.updateById(any(Order.class), anyLong())).thenReturn(1L);

        ResultVO result = orderController.deliveryOrder(1L, orderUpdate);

        assertEquals(200, result.getCode());

        verify(ticketService, times(1)).updateById(argThat(ticket -> {
            assertEquals(90, ticket.getStock(), "库存应从100减少到90");
            return true;
        }), eq(10L));
    }
}
