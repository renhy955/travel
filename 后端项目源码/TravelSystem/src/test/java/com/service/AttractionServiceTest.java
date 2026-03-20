package com.service;

import com.entity.po.Attraction;
import com.entity.query.AttractionQuery;
import com.entity.query.SimplePage;
import com.entity.vo.PaginationResultVO;
import com.mapper.AttractionMapper;
import com.service.impl.AttractionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 景点服务测试类
 * 测试问题1修复：分页显示每页展示10条
 */
@ExtendWith(MockitoExtension.class)
class AttractionServiceTest {

    @Mock
    private AttractionMapper attractionMapper;

    @InjectMocks
    private AttractionServiceImpl attractionService;

    private List<Attraction> mockAttractions;

    @BeforeEach
    void setUp() {
        mockAttractions = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            Attraction attraction = new Attraction();
            attraction.setId((long) i);
            attraction.setName("景点" + i);
            attraction.setCity("城市" + i);
            attraction.setProvince("省份" + i);
            attraction.setRating(new BigDecimal("4.5"));
            mockAttractions.add(attraction);
        }
    }

    @Test
    @DisplayName("测试分页查询 - 每页应返回10条数据")
    void testFindListByPage_ShouldReturn10RecordsPerPage() {
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(1);
        query.setPageSize(10);

        List<Attraction> firstPageData = mockAttractions.subList(0, 10);

        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class)))
                .thenReturn(25L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class)))
                .thenReturn(firstPageData);

        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        assertNotNull(result, "分页结果不应为空");
        assertEquals(10, result.getPageSize(), "每页大小应为10");
        assertEquals(10, result.getList().size(), "每页应返回10条数据");
        assertEquals(25L, result.getTotal(), "总记录数应为25");
        assertEquals(3, result.getTotalPages(), "总页数应为3");
        assertEquals(1, result.getCurrent(), "当前页应为第1页");

        verify(attractionMapper, times(1)).selectCountByCollection(any(AttractionQuery.class));
        verify(attractionMapper, times(1)).selectByParams(any(AttractionQuery.class));
    }

    @Test
    @DisplayName("测试分页查询 - 第二页应返回10条数据")
    void testFindListByPage_SecondPage_ShouldReturn10Records() {
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(2);
        query.setPageSize(10);

        List<Attraction> secondPageData = mockAttractions.subList(10, 20);

        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class)))
                .thenReturn(25L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class)))
                .thenReturn(secondPageData);

        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        assertNotNull(result, "分页结果不应为空");
        assertEquals(10, result.getPageSize(), "每页大小应为10");
        assertEquals(10, result.getList().size(), "第二页应返回10条数据");
        assertEquals(2, result.getCurrent(), "当前页应为第2页");

        verify(attractionMapper, times(1)).selectByParams(any(AttractionQuery.class));
    }

    @Test
    @DisplayName("测试分页查询 - 第三页应返回5条数据（剩余数据）")
    void testFindListByPage_ThirdPage_ShouldReturn5Records() {
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(3);
        query.setPageSize(10);

        List<Attraction> thirdPageData = mockAttractions.subList(20, 25);

        when(attractionMapper.selectCountByCollection(any(AttractionQuery.class)))
                .thenReturn(25L);
        when(attractionMapper.selectByParams(any(AttractionQuery.class)))
                .thenReturn(thirdPageData);

        PaginationResultVO<Attraction> result = attractionService.findListByPage(query);

        assertNotNull(result, "分页结果不应为空");
        assertEquals(10, result.getPageSize(), "每页大小应为10");
        assertEquals(5, result.getList().size(), "第三页应返回5条数据（剩余数据）");
        assertEquals(3, result.getCurrent(), "当前页应为第3页");
    }

    @Test
    @DisplayName("测试分页参数验证 - 无效参数应抛出异常")
    void testFindListByPage_InvalidParams_ShouldThrowException() {
        AttractionQuery query = new AttractionQuery();
        query.setCurrentPage(0);
        query.setPageSize(10);

        assertThrows(IllegalArgumentException.class, () -> {
            attractionService.findListByPage(query);
        }, "currentPage为0时应抛出IllegalArgumentException");

        query.setCurrentPage(1);
        query.setPageSize(0);

        assertThrows(IllegalArgumentException.class, () -> {
            attractionService.findListByPage(query);
        }, "pageSize为0时应抛出IllegalArgumentException");
    }

    @Test
    @DisplayName("测试SimplePage分页计算 - 验证偏移量计算")
    void testSimplePageOffsetCalculation() {
        SimplePage<Attraction> page1 = new SimplePage<>(1, 10, 25L);
        assertEquals(0, page1.getOffset(), "第1页偏移量应为0");
        assertEquals(3, page1.getTotalPages(), "总页数应为3");

        SimplePage<Attraction> page2 = new SimplePage<>(2, 10, 25L);
        assertEquals(10, page2.getOffset(), "第2页偏移量应为10");

        SimplePage<Attraction> page3 = new SimplePage<>(3, 10, 25L);
        assertEquals(20, page3.getOffset(), "第3页偏移量应为20");
    }
}
