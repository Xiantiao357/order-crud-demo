# 电商订单模块接口开发

基于 Spring Boot 3 + MyBatis Plus 实现的电商订单模块 CRUD 接口。

## 技术栈

- Spring Boot 3.2.0
- MyBatis Plus 3.5.5
- MySQL 8.0+
- Lombok
- Maven

## 项目结构

```
订单模块接口开发/
├── sql/
│   └── schema.sql                    # 数据库表结构
├── src/
│   ├── main/
│   │   ├── java/com/example/order/
│   │   │   ├── OrderApplication.java # 启动类
│   │   │   ├── common/
│   │   │   │   └── Result.java       # 统一响应结果
│   │   │   ├── config/
│   │   │   │   └── MyMetaObjectHandler.java # 自动填充处理器
│   │   │   ├── controller/
│   │   │   │   └── OrderController.java # 订单控制器
│   │   │   ├── entity/
│   │   │   │   ├── Order.java        # 订单实体
│   │   │   │   └── OrderItem.java    # 订单项实体
│   │   │   ├── exception/
│   │   │   │   ├── BusinessException.java # 业务异常
│   │   │   │   └── GlobalExceptionHandler.java # 全局异常处理
│   │   │   ├── mapper/
│   │   │   │   ├── OrderMapper.java  # 订单Mapper
│   │   │   │   └── OrderItemMapper.java # 订单项Mapper
│   │   │   └── service/
│   │   │       ├── OrderService.java # 订单服务接口
│   │   │       └── impl/
│   │   │           └── OrderServiceImpl.java # 订单服务实现
│   │   └── resources/
│   │       ├── application.yml       # 配置文件
│   │       └── mapper/
│   │           ├── OrderMapper.xml
│   │           └── OrderItemMapper.xml
│   └── test/
│       ├── java/com/example/order/
│       │   └── OrderControllerTest.java # 接口测试
│       └── resources/
│           ├── application-test.yml  # 测试配置
│           └── schema.sql             # 测试数据库结构
└── pom.xml
```

## 数据库设计

### 订单表 (t_order)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 订单ID（主键） |
| order_no | VARCHAR(64) | 订单编号（唯一） |
| user_id | BIGINT | 用户ID |
| total_amount | DECIMAL(10,2) | 订单总金额 |
| pay_amount | DECIMAL(10,2) | 实付金额 |
| freight_amount | DECIMAL(10,2) | 运费 |
| discount_amount | DECIMAL(10,2) | 优惠金额 |
| status | TINYINT | 订单状态（0-待支付，1-已支付，2-已发货，3-已完成，4-已取消，5-已退款） |
| payment_type | TINYINT | 支付方式（1-支付宝，2-微信，3-银行卡） |
| payment_time | DATETIME | 支付时间 |
| delivery_time | DATETIME | 发货时间 |
| receive_time | DATETIME | 收货时间 |
| receiver_name | VARCHAR(50) | 收货人姓名 |
| receiver_phone | VARCHAR(20) | 收货人电话 |
| receiver_address | VARCHAR(255) | 收货地址 |
| remark | VARCHAR(500) | 订单备注 |
| deleted | TINYINT | 逻辑删除（0-未删除，1-已删除） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 订单项表 (t_order_item)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 订单项ID（主键） |
| order_id | BIGINT | 订单ID |
| order_no | VARCHAR(64) | 订单编号 |
| product_id | BIGINT | 商品ID |
| product_name | VARCHAR(200) | 商品名称 |
| product_image | VARCHAR(255) | 商品图片 |
| product_price | DECIMAL(10,2) | 商品单价 |
| quantity | INT | 购买数量 |
| total_amount | DECIMAL(10,2) | 小计金额 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 快速开始

### 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 执行数据库脚本

执行 `sql/schema.sql` 文件创建表结构和测试数据。

### 3. 修改配置文件

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

或者直接运行 `OrderApplication.java` 主类。

项目启动后访问：http://localhost:8080/api

## API 接口文档

### 1. 创建订单

**POST** `/api/orders`

请求示例：
```json
{
  "userId": 1001,
  "totalAmount": 599.00,
  "payAmount": 579.00,
  "freightAmount": 10.00,
  "discountAmount": 30.00,
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "receiverAddress": "北京市朝阳区xxx街道xxx小区1号楼101",
  "remark": "请尽快发货"
}
```

响应示例：
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "ORD1704067200000ABCD",
    "userId": 1001,
    "totalAmount": 599.00,
    "payAmount": 579.00,
    "status": 0,
    ...
  },
  "timestamp": 1704067200000
}
```

### 2. 根据ID查询订单

**GET** `/api/orders/{id}`

响应示例：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD202401010001",
    "userId": 1001,
    ...
  },
  "timestamp": 1704067200000
}
```

### 3. 根据订单编号查询订单

**GET** `/api/orders/no/{orderNo}`

### 4. 分页查询订单列表

**GET** `/api/orders/page?pageNum=1&pageSize=10&userId=1001&status=0`

参数说明：
- `pageNum`: 页码（默认1）
- `pageSize`: 每页数量（默认10）
- `userId`: 用户ID（可选）
- `status`: 订单状态（可选）

### 5. 更新订单

**PUT** `/api/orders/{id}`

请求示例：
```json
{
  "receiverName": "李四",
  "receiverPhone": "13900139000",
  "receiverAddress": "上海市浦东新区xxx路xxx号",
  "remark": "更新备注"
}
```

### 6. 更新订单状态

**PUT** `/api/orders/{id}/status?status=1`

### 7. 取消订单

**PUT** `/api/orders/{id}/cancel`

### 8. 删除订单（逻辑删除）

**DELETE** `/api/orders/{id}`

## 运行测试

```bash
mvn test
```

测试使用 H2 内存数据库，无需配置 MySQL。

## 订单状态流转

```
待支付(0) -> 已支付(1) -> 已发货(2) -> 已完成(3)
    ↓
已取消(4)
    ↓
已退款(5)
```

## 注意事项

1. 订单编号由系统自动生成，格式为：ORD + 时间戳 + 4位随机字符
2. 只有待支付状态的订单可以取消
3. 订单删除为逻辑删除，不会真正删除数据
4. 创建时间和更新时间由 MyBatis Plus 自动填充

## 后续优化建议

1. 添加订单项管理接口
2. 集成 Redis 缓存
3. 添加分布式事务支持
4. 集成消息队列处理异步任务
5. 添加接口文档（Swagger/Knife4j）
6. 添加日志追踪功能
7. 添加接口限流和熔断