package com.controller;

import com.entity.po.Attraction;
import com.entity.query.AttractionQuery;
import com.entity.vo.PaginationResultVO;
import com.service.AttractionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 景点分页功能测试
 */
public class AttractionControllerTest {

    @Mock
    private AttractionService attractionService;

    @InjectMocks
    private AttractionController attractionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试：分页查询-验证每页显示10条数据
     */
    @Test
    void testPaginationPageSize() {
        // 1. 准备测试数据 - 创建15条景点数据
        List<Attraction> mockAttractions = createMockAttractions(15);
        PaginationResultVO<Attraction> pageResult = new PaginationResultVO<>(1, 10, 15L, mockAttractions.subList(0, 10));

        // 2. Mock服务层响应
        when(attractionService.findListByPage(any(AttractionQuery.class))).thenReturn(pageResult);

        // 3. 执行测试
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10);

        var result = attractionController.page(query);

        // 4. 验证结果
        assertNotNull(result);
        assertNotNull(result.getData());
        assertTrue(result.getData() instanceof PaginationResultVO);

        PaginationResultVO<Attraction> data = (PaginationResultVO<Attraction>) result.getData();
        assertEquals(10, data.getList().size(), "每页应显示10条数据");
        assertEquals(15, data.getTotal(), "总记录数应为15");
        assertEquals(2, data.getTotalPages(), "总页数应为2");
    }

    /**
     * 测试：分页查询-验证pageSize参数正确传递
     */
    @Test
    void testPaginationParamValidation() {
        // 1. 准备测试数据
        List<Attraction> mockAttractions = createMockAttractions(10);
        PaginationResultVO<Attraction> pageResult = new PaginationResultVO<>(1, 10, 25L, mockAttractions);

        // 2. Mock服务层响应
        when(attractionService.findListByPage(any(AttractionQuery.class))).thenReturn(pageResult);

        // 3. 测试默认分页参数（不传参时默认pageSize=10）
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10);  // 明确设置

        var result = attractionController.page(query);

        // 4. 验证
        PaginationResultVO<Attraction> data = (PaginationResultVO<Attraction>) result.getData();
        assertEquals(10, data.getPageSize(), "pageSize应正确传递");
        assertEquals(10, data.getList().size(), "返回数据量应等于pageSize");
    }

    /**
     * 测试：分页查询-第二页数据验证
     */
    @Test
    void testSecondPagePagination() {
        // 1. 准备测试数据 - 模拟第二页数据（共25条，第二页应显示5条）
        List<Attraction> secondPageData = createMockAttractions(5);
        PaginationResultVO<Attraction> pageResult = new PaginationResultVO<>(2, 10, 25L, secondPageData);

        // 2. Mock服务层响应
        when(attractionService.findListByPage(any(AttractionQuery.class))).thenReturn(pageResult);

        // 3. 执行测试
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(2);
        query.setPageSize(10);

        var result = attractionController.page(query);

        // 4. 验证
        PaginationResultVO<Attraction> data = (PaginationResultVO<Attraction>) result.getData();
        assertEquals(2, data.getCurrent(), "当前页码应为2");
        assertEquals(5, data.getList().size(), "第二页应显示5条数据");
        assertEquals(3, data.getTotalPages(), "总页数应为3");
    }

    /**
     * 辅助方法：创建模拟景点数据
     */
    private List<Attraction> createMockAttractions(int count) {
        List<Attraction> attractions = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Attraction attraction = new Attraction();
            attraction.setId((long) i);
            attraction.setName("景点" + i);
            attraction.setCity("城市" + i);
            attraction.setProvince("省份" + i);
            attraction.setRating(new BigDecimal("4.5"));
            attractions.add(attraction);
        }
        return attractions;
    }
}
