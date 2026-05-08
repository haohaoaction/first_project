# 基于Spring的跨境电商多语言电商系统

## 项目概述

这是一个本科毕业设计项目——跨境电商多语言电商系统。支持8种语言（中文简繁体、英语、日语、韩语、马来语、德语、法语），包含用户端、商家端和管理员端三个角色。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: Spring Data JPA + Hibernate
- **数据库**: MySQL 8.0
- **认证**: JWT (jjwt 0.11.5)
- **工具**: Lombok
- **Java版本**: 1.8

### 前端
- **框架**: Vue 3.5 + Vite 7.3
- **UI库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 5
- **国际化**: Vue I18n
- **图表**: ECharts
- **HTTP客户端**: Axios

## 项目结构

```
Online-shoppingProject/
├── src/main/java/com/ecommerce/onlineshopping/
│   ├── config/           # 配置类
│   │   ├── WebConfig.java         # Web配置（拦截器）
│   │   └── DataInitializer.java   # 数据初始化
│   ├── controller/       # 控制器层
│   │   ├── AuthController.java    # 认证（登录/注册）
│   │   ├── GoodsController.java   # 商品（支持多语言）
│   │   ├── CartController.java    # 购物车
│   │   ├── OrderController.java   # 订单
│   │   ├── ShopController.java    # 店铺
│   │   ├── CategoryController.java # 分类
│   │   ├── ProductController.java  # 商品管理
│   │   ├── MerchantController.java # 商家
│   │   ├── AdminController.java    # 管理员
│   │   ├── AnalyticsController.java # 数据分析
│   │   └── ...
│   ├── model/            # 实体类
│   │   ├── User.java              # 用户（USER/MERCHANT/ADMIN）
│   │   ├── Product.java           # 商品（goods_info表）
│   │   ├── GoodsLanguage.java     # 商品多语言（goods_language表）
│   │   ├── Shop.java              # 店铺
│   │   ├── Category.java          # 分类
│   │   ├── Cart.java              # 购物车
│   │   ├── Order.java             # 订单
│   │   ├── OrderItem.java         # 订单项
│   │   ├── Comment.java           # 评论
│   │   ├── UserAddress.java       # 收货地址
│   │   └── UserCollect.java       # 收藏
│   ├── repository/       # 数据访问层
│   ├── service/          # 业务逻辑层
│   │   ├── ProductService.java    # 商品服务（含多语言处理）
│   │   ├── OrderService.java      # 订单服务
│   │   ├── CartService.java       # 购物车服务
│   │   ├── UserService.java       # 用户服务
│   │   ├── ShopService.java       # 店铺服务
│   │   ├── CurrencyService.java   # 货币转换
│   │   ├── AnalyticsService.java  # 数据分析
│   │   └── ...
│   ├── interceptor/      # 拦截器
│   │   └── LoginInterceptor.java  # 登录拦截
│   ├── dto/              # 数据传输对象
│   ├── common/           # 通用类
│   │   └── Result.java            # 统一响应格式
│   ├── exception/        # 异常处理
│   │   └── GlobalExceptionHandler.java
│   └── util/             # 工具类
│       └── JwtUtils.java          # JWT工具
├── src/main/resources/
│   └── application.yml   # 配置文件
└── frontend/
    └── src/
        ├── views/          # 页面组件
        │   ├── Home.vue           # 首页
        │   ├── Login.vue          # 登录
        │   ├── Register.vue       # 注册
        │   ├── ProductDetail.vue  # 商品详情
        │   ├── Cart.vue           # 购物车
        │   ├── OrderList.vue      # 订单列表
        │   ├── SearchList.vue     # 搜索结果
        │   ├── user/              # 用户中心
        │   ├── merchant/          # 商家后台
        │   └── admin/             # 管理员后台
        ├── components/     # 组件
        │   ├── LangSwitch.vue     # 语言切换
        │   └── CurrencySwitch.vue # 货币切换
        ├── stores/         # Pinia状态
        │   └── user.js            # 用户状态
        ├── router/         # 路由配置
        │   └── index.js
        └── i18n/           # 国际化配置
```

## 核心功能

### 1. 多语言支持
- **前端**: Vue I18n 实现界面翻译，支持8种语言切换
- **后端**: `goods_language` 表存储商品翻译，通过 `lang` 参数查询
- **回退机制**: 请求语言无数据时自动回退到英文

### 2. 用户系统
- 三种角色：USER（普通用户）、MERCHANT（商家）、ADMIN（管理员）
- JWT Token 认证，存储在 sessionStorage
- 登录拦截器 `LoginInterceptor` 保护需要认证的接口

### 3. 商品管理
- 商品列表支持分类筛选、关键词搜索、价格区间、排序
- 商品详情支持多语言切换
- 推荐算法：热门推荐 + 协同过滤（ItemCF）

### 4. 订单流程
购物车 → 创建订单 → 支付（模拟） → 商家发货 → 完成

### 5. 数据分析
- 管理员：平台整体数据统计
- 商家：店铺销售分析、买家偏好分析

## 数据库关键表

| 表名 | 说明 |
|------|------|
| sys_user | 用户表 |
| goods_info | 商品表 |
| goods_language | 商品多语言表 |
| shop | 店铺表 |
| category | 分类表 |
| cart | 购物车表 |
| order_info | 订单表 |
| order_item | 订单项表 |
| user_address | 收货地址表 |
| user_collect | 收藏表 |
| comment | 评论表 |

## API 端点

### 认证相关
- `POST /api/auth/login` - 登录
- `POST /api/auth/register` - 注册

### 商品相关
- `GET /api/goods/list?lang={lang}` - 商品列表（支持多语言）
- `GET /api/goods/detail/{id}?lang={lang}` - 商品详情（支持多语言）
- `GET /api/goods/hot` - 热门商品
- `GET /api/goods/recommend/{id}` - 相关推荐

### 购物车
- `GET /api/cart/list` - 购物车列表
- `POST /api/cart/add` - 添加商品
- `PUT /api/cart/update` - 更新数量
- `DELETE /api/cart/remove/{id}` - 删除商品

### 订单
- `POST /api/orders/create` - 创建订单
- `GET /api/orders/list` - 订单列表
- `PUT /api/orders/pay/{id}` - 支付订单

## 前端路由

| 路径 | 页面 | 权限 |
|------|------|------|
| `/` | 首页 | 公开 |
| `/login` | 登录 | 公开 |
| `/register` | 注册 | 公开 |
| `/product/:id` | 商品详情 | 公开 |
| `/cart` | 购物车 | 需登录 |
| `/orders` | 订单列表 | 需登录 |
| `/user/*` | 用户中心 | 需登录 |
| `/merchant/*` | 商家后台 | 需商家角色 |
| `/admin/*` | 管理员后台 | 需管理员角色 |

## 如何运行

### 后端
```bash
# 确保 MySQL 运行，数据库 ecommerce_db 已创建
cd Online-shoppingProject
mvn spring-boot:run
```

### 前端
```bash
cd frontend
npm install
npm run dev
```

### 访问地址
- 前端: http://localhost:5173
- 后端API: http://localhost:8080

## 配置说明

### application.yml 关键配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce_db
    username: root
    password: "123456"
  jpa:
    hibernate:
      ddl-auto: update  # 自动更新表结构
```

## 注意事项

1. JPA 配置为 `ddl-auto: update`，会自动创建/更新表结构
2. 多语言功能通过 `lang` 参数控制，如 `/api/goods/list?lang=en-US`
3. 前端语言切换会刷新页面以加载新语言数据
4. 管理员和商家后台有独立的登录验证逻辑
