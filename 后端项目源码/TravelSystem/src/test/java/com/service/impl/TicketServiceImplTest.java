package com.service.impl;

import com.entity.po.Ticket;
import com.mapper.TicketMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 门票服务测试类
 * 用于测试库存扣减功能
 */
@ExtendWith(MockitoExtension.class)
public class TicketServiceImplTest {

    @Mock
    private TicketMapper ticketMapper;

    @InjectMocks
    private TicketServiceImpl ticketService;

    private Ticket mockTicket;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        mockTicket = new Ticket();
        mockTicket.setId(1L);
        mockTicket.setAttractionId(1L);
        mockTicket.setTicketType("成人票");
        mockTicket.setPrice(new BigDecimal("100.00"));
        mockTicket.setStock(100); // 初始库存100
    }

    @Test
    @DisplayName("测试扣减库存 - 库存充足时应该成功")
    void testDecreaseStock_Success() {
        // Mock Mapper行为 - 扣减成功，返回影响行数1
        when(ticketMapper.decreaseStock(1L, 5)).thenReturn(1L);

        // 执行测试
        Long result = ticketService.decreaseStock(1L, 5);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result);
        verify(ticketMapper, times(1)).decreaseStock(1L, 5);
    }

    @Test
    @DisplayName("测试扣减库存 - 库存不足时应该失败")
    void testDecreaseStock_InsufficientStock() {
        // Mock Mapper行为 - 库存不足，返回影响行数0
        when(ticketMapper.decreaseStock(1L, 200)).thenReturn(0L);

        // 执行测试
        Long result = ticketService.decreaseStock(1L, 200);

        // 验证结果 - 应该返回0，表示扣减失败
        assertNotNull(result);
        assertEquals(0L, result);
        verify(ticketMapper, times(1)).decreaseStock(1L, 200);
    }

    @Test
    @DisplayName("测试扣减库存 - 扣减数量为0时")
    void testDecreaseStock_ZeroQuantity() {
        // Mock Mapper行为
        when(ticketMapper.decreaseStock(1L, 0)).thenReturn(1L);

        // 执行测试
        Long result = ticketService.decreaseStock(1L, 0);

        // 验证结果
        assertEquals(1L, result);
        verify(ticketMapper, times(1)).decreaseStock(1L, 0);
    }

    @Test
    @DisplayName("测试扣减库存 - 精确扣减到0库存")
    void testDecreaseStock_ExactStock() {
        // 准备数据 - 库存正好等于扣减数量
        when(ticketMapper.decreaseStock(1L, 100)).thenReturn(1L);

        // 执行测试
        Long result = ticketService.decreaseStock(1L, 100);

        // 验证结果 - 应该成功，库存正好等于扣减数量
        assertEquals(1L, result);
        verify(ticketMapper, times(1)).decreaseStock(1L, 100);
    }

    @Test
    @DisplayName("测试扣减库存 - 多次扣减后库存正确")
    void testDecreaseStock_MultipleDecrements() {
        // 模拟多次扣减库存
        when(ticketMapper.decreaseStock(1L, 10)).thenReturn(1L);
        when(ticketMapper.decreaseStock(1L, 20)).thenReturn(1L);
        when(ticketMapper.decreaseStock(1L, 30)).thenReturn(1L);

        // 执行多次扣减
        Long result1 = ticketService.decreaseStock(1L, 10);
        Long result2 = ticketService.decreaseStock(1L, 20);
        Long result3 = ticketService.decreaseStock(1L, 30);

        // 验证所有扣减都成功
        assertEquals(1L, result1);
        assertEquals(1L, result2);
        assertEquals(1L, result3);

        verify(ticketMapper, times(1)).decreaseStock(1L, 10);
        verify(ticketMapper, times(1)).decreaseStock(1L, 20);
        verify(ticketMapper, times(1)).decreaseStock(1L, 30);
    }

    @Test
    @DisplayName("测试扣减库存 - 负数数量应该处理")
    void testDecreaseStock_NegativeQuantity() {
        // Mock Mapper行为 - 负数数量可能导致异常或返回0
        when(ticketMapper.decreaseStock(1L, -5)).thenReturn(0L);

        // 执行测试
        Long result = ticketService.decreaseStock(1L, -5);

        // 验证结果
        assertEquals(0L, result);
    }

    @Test
    @DisplayName("测试扣减库存 - 不存在的门票ID")
    void testDecreaseStock_NonExistentTicket() {
        // Mock Mapper行为 - 不存在的门票返回0
        when(ticketMapper.decreaseStock(999L, 5)).thenReturn(0L);

        // 执行测试
        Long result = ticketService.decreaseStock(999L, 5);

        // 验证结果
        assertEquals(0L, result);
        verify(ticketMapper, times(1)).decreaseStock(999L, 5);
    }

    @Test
    @DisplayName("测试扣减库存 - 验证SQL参数传递正确")
    void testDecreaseStock_VerifyParameters() {
        // 执行测试
        ticketService.decreaseStock(1L, 5);

        // 验证Mapper方法被调用，且参数正确
        verify(ticketMapper).decreaseStock(eq(1L), eq(5));
    }
}
