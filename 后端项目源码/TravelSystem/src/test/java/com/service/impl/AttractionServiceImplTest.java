package com.service.impl;

import com.entity.po.Attraction;
import com.entity.query.AttractionQuery;
import com.entity.vo.PaginationResultVO;
import com.mapper.AttractionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 景点服务测试类
 * 用于测试分页显示功能
 */
@ExtendWith(MockitoExtension.class)
public class AttractionServiceImplTest {

    @Mock
    private AttractionMapper attractionMapper;

    @InjectMocks
    private AttractionServiceImpl attractionService;

    private List<Attraction> mockAttractions;

    @BeforeEach
    void setUp() {
        // 准备测试数据 - 创建15条景点数据
        mockAttractions = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            Attraction attraction = new Attraction();
            attraction.setId((long) i);
            attraction.setName("景点" + i);
            attraction.setCity("城市" + (i % 3 + 1));
            attraction.setProvince("省份" + (i % 2 + 1));
            mockAttractions.add(attraction);
        }
    }

    @Test
    @DisplayName("测试分页查询 - 每页10条，第一页")
    void testFindListByPage_PageSize10_FirstPage() {
        // 准备查询参数
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10);

        // Mock Mapper行为
        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class))).thenReturn(15L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class)))
            .thenReturn(mockAttractions.subList(0, 10));

        // 执行测试
        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        // 验证结果
        assertNotNull(result);
        assertEquals(15L, result.getTotal());
        assertEquals(1, result.getCurrent());
        assertEquals(10, result.getPageSize());
        assertEquals(2, result.getTotalPages()); // 15条数据，每页10条，共2页
        assertNotNull(result.getList());
        assertEquals(10, result.getList().size()); // 第一页应该有10条数据
    }

    @Test
    @DisplayName("测试分页查询 - 每页10条，第二页")
    void testFindListByPage_PageSize10_SecondPage() {
        // 准备查询参数
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(2);
        query.setPageSize(10);

        // Mock Mapper行为
        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class))).thenReturn(15L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class)))
            .thenReturn(mockAttractions.subList(10, 15));

        // 执行测试
        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        // 验证结果
        assertNotNull(result);
        assertEquals(15L, result.getTotal());
        assertEquals(2, result.getCurrent());
        assertEquals(10, result.getPageSize());
        assertEquals(2, result.getTotalPages());
        assertNotNull(result.getList());
        assertEquals(5, result.getList().size()); // 第二页应该有5条数据
    }

    @Test
    @DisplayName("测试分页查询 - 验证分页大小为10（修复问题1）")
    void testFindListByPage_VerifyPageSizeIs10() {
        // 准备查询参数 - 模拟前端传入的pageSize=10
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10); // 期望每页10条

        // Mock Mapper行为
        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class))).thenReturn(20L);
        
        List<Attraction> pageData = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Attraction attraction = new Attraction();
            attraction.setId((long) i);
            attraction.setName("景点" + i);
            pageData.add(attraction);
        }
        when(attractionMapper.selectByParams(any(AttractionQuery.class))).thenReturn(pageData);

        // 执行测试
        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        // 验证分页大小确实是10
        assertEquals(10, result.getPageSize(), "分页大小应该是10，而不是8");
        assertEquals(10, result.getList().size(), "返回的数据条数应该是10");
    }

    @Test
    @DisplayName("测试分页查询 - 无效分页参数应该抛出异常")
    void testFindListByPage_InvalidParams() {
        // 测试无效的分页参数
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(0); // 无效的页码
        query.setPageSize(10);

        // 验证抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            attractionService.findListByPage(query);
        });
    }

    @Test
    @DisplayName("测试分页查询 - 空数据情况")
    void testFindListByPage_EmptyData() {
        // 准备查询参数
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10);

        // Mock Mapper行为 - 返回空数据
        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class))).thenReturn(0L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class))).thenReturn(new ArrayList<>());

        // 执行测试
        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        // 验证结果
        assertNotNull(result);
        assertEquals(0L, result.getTotal());
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotalPages());
    }
}
