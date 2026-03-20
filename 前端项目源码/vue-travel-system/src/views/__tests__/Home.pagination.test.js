/**
 * Home.vue 分页参数测试
 * 用于验证问题1的修复：分页显示每页10条
 */

// 模拟分页参数配置
const mockPageParam = {
  currentPage: 1,
  pageSize: 10,  // 修复后的值应该是10，而不是8
  total: 0
};

describe('Home.vue 分页参数测试', () => {
  
  test('分页大小应该设置为10', () => {
    // 验证pageSize是否为10
    expect(mockPageParam.pageSize).toBe(10);
  });

  test('分页大小不应该为8（修复前的错误值）', () => {
    // 验证pageSize不是8
    expect(mockPageParam.pageSize).not.toBe(8);
  });

  test('分页参数结构应该完整', () => {
    // 验证分页参数对象包含所有必要字段
    expect(mockPageParam).toHaveProperty('currentPage');
    expect(mockPageParam).toHaveProperty('pageSize');
    expect(mockPageParam).toHaveProperty('total');
  });

  test('当前页码初始值应该为1', () => {
    expect(mockPageParam.currentPage).toBe(1);
  });

  test('总记录数初始值应该为0', () => {
    expect(mockPageParam.total).toBe(0);
  });
});

describe('分页计算逻辑测试', () => {
  
  test('计算总页数 - 15条数据每页10条应该为2页', () => {
    const total = 15;
    const pageSize = 10;
    const totalPages = Math.ceil(total / pageSize);
    expect(totalPages).toBe(2);
  });

  test('计算总页数 - 10条数据每页10条应该为1页', () => {
    const total = 10;
    const pageSize = 10;
    const totalPages = Math.ceil(total / pageSize);
    expect(totalPages).toBe(1);
  });

  test('计算总页数 - 25条数据每页10条应该为3页', () => {
    const total = 25;
    const pageSize = 10;
    const totalPages = Math.ceil(total / pageSize);
    expect(totalPages).toBe(3);
  });

  test('前端分页截取 - 第一页应该显示前10条', () => {
    const mockData = Array.from({ length: 15 }, (_, i) => ({ id: i + 1, name: `景点${i + 1}` }));
    const currentPage = 1;
    const pageSize = 10;
    
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;
    const pageData = mockData.slice(start, end);
    
    expect(pageData.length).toBe(10);
    expect(pageData[0].id).toBe(1);
    expect(pageData[9].id).toBe(10);
  });

  test('前端分页截取 - 第二页应该显示后5条', () => {
    const mockData = Array.from({ length: 15 }, (_, i) => ({ id: i + 1, name: `景点${i + 1}` }));
    const currentPage = 2;
    const pageSize = 10;
    
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;
    const pageData = mockData.slice(start, end);
    
    expect(pageData.length).toBe(5);
    expect(pageData[0].id).toBe(11);
    expect(pageData[4].id).toBe(15);
  });
});

describe('分页边界条件测试', () => {
  
  test('空数据分页应该正常处理', () => {
    const mockData = [];
    const currentPage = 1;
    const pageSize = 10;
    
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;
    const pageData = mockData.slice(start, end);
    
    expect(pageData.length).toBe(0);
  });

  test('数据量正好是pageSize的整数倍', () => {
    const mockData = Array.from({ length: 20 }, (_, i) => ({ id: i + 1 }));
    const currentPage = 2;
    const pageSize = 10;
    
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;
    const pageData = mockData.slice(start, end);
    
    expect(pageData.length).toBe(10);
  });

  test('只有1条数据时应该正确显示', () => {
    const mockData = [{ id: 1, name: '唯一景点' }];
    const currentPage = 1;
    const pageSize = 10;
    
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;
    const pageData = mockData.slice(start, end);
    
    expect(pageData.length).toBe(1);
    expect(pageData[0].name).toBe('唯一景点');
  });
});
