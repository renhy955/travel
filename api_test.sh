#!/bin/bash
# API测试脚本 - 智能旅游订票系统

BASE_URL="http://localhost:8080/api"

echo "=== 智能旅游订票系统 - API测试脚本 ==="
echo ""

# 检查服务是否启动
check_service() {
    echo "1. 检查服务是否启动..."
    if curl -s -m 3 "$BASE_URL/attraction/list" > /dev/null; then
        echo "   ✓ 服务已启动"
        return 0
    else
        echo "   ✗ 服务未启动，请先启动后端服务（默认端口: 8080）"
        return 1
    fi
}

# 测试1：分页查询
test_pagination() {
    echo ""
    echo "2. 测试分页查询 - 每页10条..."
    
    # 调用分页接口
    RESPONSE=$(curl -s -X POST "$BASE_URL/attraction/page" \
        -H "Content-Type: application/json" \
        -d '{"currentPage":1,"pageSize":10,"orderBy":"rating DESC"}')
    
    # 检查返回结果
    if echo "$RESPONSE" | grep -q '"code":200'; then
        echo "   ✓ 接口调用成功"
        
        # 检查返回的列表数量
        ITEM_COUNT=$(echo "$RESPONSE" | grep -o '"list":\[' | wc -l)
        if [ "$ITEM_COUNT" -gt 0 ]; then
            # 提取list的长度（简单方式）
            echo "   ✓ 返回数据格式正确"
            
            # 检查pageSize
            if echo "$RESPONSE" | grep -q '"pageSize":10'; then
                echo "   ✓ pageSize=10 正确"
            else
                echo "   ? pageSize值（需要看实际返回）"
                echo "     响应预览: $(echo "$RESPONSE" | cut -c 1-200)..."
            fi
        fi
    else
        echo "   ? 接口响应: $(echo "$RESPONSE" | cut -c 1-100)"
    fi
}

# 测试2：list接口（前端实际调用的接口）
test_list_endpoint() {
    echo ""
    echo "3. 测试list接口（前端实际调用）..."
    
    RESPONSE=$(curl -s -X POST "$BASE_URL/attraction/list" \
        -H "Content-Type: application/json" \
        -d '{"orderBy":"rating DESC"}')
    
    if echo "$RESPONSE" | grep -q '"code":200'; then
        echo "   ✓ list接口调用成功"
        # 统计返回的数据量
        DATA_COUNT=$(echo "$RESPONSE" | tr ',' '\n' | grep -c '"id":')
        echo "   ✓ 返回 $DATA_COUNT 条数据（由前端分页展示）"
    else
        echo "   ? 接口响应: $(echo "$RESPONSE" | cut -c 1-100)"
    fi
}

# 测试3：检查前端pageSize配置
test_frontend_pagesize() {
    echo ""
    echo "4. 检查前端pageSize配置..."
    
    FRONTEND_FILE="/Users/edy/Downloads/travel/前端项目源码/vue-travel-system/src/views/Home.vue"
    if [ -f "$FRONTEND_FILE" ]; then
        PAGESIZE=$(grep -A5 'pageParam:' "$FRONTEND_FILE" | grep 'pageSize:' | head -1)
        if echo "$PAGESIZE" | grep -q 'pageSize: *10'; then
            echo "   ✓ 前端pageSize配置为10"
        else
            echo "   当前配置: $PAGESIZE"
        fi
    else
        echo "   前端文件不存在，请检查路径"
    fi
}

# 测试4：订单发货接口测试（需要有测试数据）
test_delivery_order() {
    echo ""
    echo "5. 订单发货逻辑说明..."
    echo "   请按以下步骤手动测试："
    echo "   1) 在t_ticket表中找到一个门票，记录stock值"
    echo "   2) 在t_order表中找到或创建一个status='PAID'的订单，关联到上述门票"
    echo "   3) 调用发货接口: "
    echo "      curl -X PUT $BASE_URL/order/[订单ID]/delivery -H 'Content-Type: application/json' -d '{\"remark\":\"测试\"}'"
    echo "   4) 验证t_ticket.stock = 原stock - t_order.quantity"
    echo "   5) 验证订单status变为'DELIVERED'"
}

# 显示数据库查询语句
show_sql_queries() {
    echo ""
    echo "6. 数据库验证SQL语句..."
    echo "   查询门票库存: SELECT id, attraction_id, stock FROM t_ticket WHERE id = [门票ID];"
    echo "   查询订单状态: SELECT id, ticket_id, quantity, status FROM t_order WHERE id = [订单ID];"
    echo "   分页查询景点: SELECT * FROM t_attraction ORDER BY rating DESC LIMIT 0,10;"
}

# 执行测试
check_service
if [ $? -eq 0 ]; then
    test_pagination
    test_list_endpoint
fi
test_frontend_pagesize
test_delivery_order
show_sql_queries

echo ""
echo "=== 测试完成 ==="
