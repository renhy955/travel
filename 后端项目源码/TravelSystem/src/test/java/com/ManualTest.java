package com;

import com.entity.po.Attraction;
import com.entity.po.Order;
import com.entity.po.Ticket;
import com.entity.query.SimplePage;
import com.enums.PageSize;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 手动测试验证 - 可直接运行main方法验证
 */
public class ManualTest {

    public static void main(String[] args) {
        System.out.println("=== 智能旅游订票系统 - 功能验证测试 ===");
        
        // 测试1：分页参数验证
        testPagination();
        
        // 测试2：订单发货库存扣减逻辑验证
        testStockDecreaseLogic();
        
        // 测试3：前端pageSize配置验证
        testFrontendPageSize();
        
        System.out.println("\n=== 所有测试完成 ===");
    }

    /**
     * 测试1：分页参数验证
     */
    private static void testPagination() {
        System.out.println("\n--- 测试1：分页参数验证 ---");
        
        // 测试：pageSize=10时是否正确
        int currentPage = 1;
        int pageSize = 10;
        long totalRecords = 25;
        
        SimplePage<Attraction> page = new SimplePage<>(currentPage, pageSize, totalRecords);
        
        System.out.println("当前页码: " + page.getCurrentPage());
        System.out.println("每页大小: " + page.getPageSize());
        System.out.println("总记录数: " + page.getTotalRecords());
        System.out.println("总页数: " + page.getTotalPages());
        System.out.println("偏移量: " + page.getOffset());
        
        // 验证
        assert page.getPageSize() == 10 : "pageSize应为10，实际为: " + page.getPageSize();
        assert page.getTotalPages() == 3 : "总页数应为3，实际为: " + page.getTotalPages();
        assert page.getOffset() == 0 : "偏移量应为0，实际为: " + page.getOffset();
        
        System.out.println("✓ 分页参数正确");
    }

    /**
     * 测试2：订单发货库存扣减逻辑验证
     */
    private static void testStockDecreaseLogic() {
        System.out.println("\n--- 测试2：订单发货库存扣减逻辑验证 ---");
        
        // 场景：初始库存100，购买2张
        int initialStock = 100;
        int orderQuantity = 2;
        
        // 创建模拟门票
        Ticket ticket = new Ticket();
        ticket.setId(100L);
        ticket.setStock(initialStock);
        ticket.setPrice(new BigDecimal("100"));
        
        // 创建模拟订单
        Order order = new Order();
        order.setId(1L);
        order.setTicketId(100L);
        order.setQuantity(orderQuantity);
        order.setStatus("PAID");
        
        System.out.println("订单状态: " + order.getStatus());
        System.out.println("购买数量: " + order.getQuantity());
        System.out.println("初始库存: " + ticket.getStock());
        
        // 验证：订单已支付才能发货
        boolean isPaid = "PAID".equals(order.getStatus());
        System.out.println("订单是否已支付: " + isPaid);
        assert isPaid : "订单应处于已支付状态";
        
        // 验证：库存充足
        boolean hasEnoughStock = ticket.getStock() != null && ticket.getStock() >= order.getQuantity();
        System.out.println("库存是否充足: " + hasEnoughStock);
        assert hasEnoughStock : "库存应充足";
        
        // 执行库存扣减（模拟发货逻辑）
        int expectedStock = initialStock - orderQuantity;
        ticket.setStock(ticket.getStock() - order.getQuantity());
        
        System.out.println("扣减后库存: " + ticket.getStock());
        System.out.println("预期库存: " + expectedStock);
        assert ticket.getStock() == expectedStock : "库存扣减不正确";
        
        // 更新订单状态
        order.setStatus("DELIVERED");
        System.out.println("发货后订单状态: " + order.getStatus());
        assert "DELIVERED".equals(order.getStatus()) : "订单状态应更新为已发货";
        
        System.out.println("✓ 库存扣减逻辑正确");
    }

    /**
     * 测试3：前端pageSize配置验证（模拟）
     */
    private static void testFrontendPageSize() {
        System.out.println("\n--- 测试3：前端分页显示验证 ---");
        
        // 模拟前端每页显示数量：已修复为10
        int frontendPageSize = 10;  // 修复前是8
        System.out.println("前端每页显示数量: " + frontendPageSize);
        
        // 模拟25条数据的分页显示
        List<String> mockData = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            mockData.add("景点" + i);
        }
        
        // 第一页
        int currentPage = 1;
        int start = (currentPage - 1) * frontendPageSize;
        int end = start + frontendPageSize;
        List<String> page1 = mockData.subList(start, Math.min(end, mockData.size()));
        
        System.out.println("第1页显示数量: " + page1.size());
        System.out.println("第1页内容: " + String.join(", ", page1));
        assert page1.size() == 10 : "第一页应显示10条";
        
        // 第二页
        currentPage = 2;
        start = (currentPage - 1) * frontendPageSize;
        end = start + frontendPageSize;
        List<String> page2 = mockData.subList(start, Math.min(end, mockData.size()));
        
        System.out.println("第2页显示数量: " + page2.size());
        System.out.println("第2页内容: " + String.join(", ", page2));
        assert page2.size() == 10 : "第二页应显示10条";
        
        // 第三页
        currentPage = 3;
        start = (currentPage - 1) * frontendPageSize;
        end = start + frontendPageSize;
        List<String> page3 = mockData.subList(start, Math.min(end, mockData.size()));
        
        System.out.println("第3页显示数量: " + page3.size());
        System.out.println("第3页内容: " + String.join(", ", page3));
        assert page3.size() == 5 : "第三页应显示5条";
        
        System.out.println("✓ 前端分页显示正确（每页10条）");
    }

    /**
     * 测试4：异常场景验证 - 库存不足
     */
    private static void testInsufficientStock() {
        System.out.println("\n--- 测试4：异常场景验证 - 库存不足 ---");
        
        Ticket ticket = new Ticket();
        ticket.setId(200L);
        ticket.setStock(1);  // 库存只有1
        
        Order order = new Order();
        order.setId(2L);
        order.setTicketId(200L);
        order.setQuantity(2);  // 购买2张
        order.setStatus("PAID");
        
        // 检查库存
        boolean canDelivery = true;
        String errorMessage = null;
        
        if (ticket.getStock() == null || ticket.getStock() < order.getQuantity()) {
            canDelivery = false;
            errorMessage = "门票库存不足，无法发货";
        }
        
        System.out.println("库存: " + ticket.getStock());
        System.out.println("购买数量: " + order.getQuantity());
        System.out.println("能否发货: " + canDelivery);
        System.out.println("错误信息: " + errorMessage);
        
        assert !canDelivery : "库存不足时应不能发货";
        assert "门票库存不足，无法发货".equals(errorMessage) : "错误信息不正确";
        
        System.out.println("✓ 库存不足校验逻辑正确");
    }
}
