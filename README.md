# 🍜 美食管理系统 (Food Management System)

一个功能完善的美食管理系统，支持用户注册登录、美食分类管理、美食信息管理、评价收藏等功能。

## 🛠 技术栈

### Frontend
- Vue 2.7 + Vue Router + Vuex
- Element UI 组件库
- Axios HTTP 客户端
- Nginx (生产环境)

### Backend
- Spring Boot 2.7
- JPA + MyBatis-Plus 双ORM框架
- Spring Security + JWT 安全认证
- Spring Cache + Redis 缓存管理

### Database
- MySQL 8.0 (主数据库)
- Redis 7 (缓存)

## 📊 数据库设计

系统包含5张核心数据表：

| 表名 | 说明 |
|------|------|
| `sys_user` | 用户信息表 |
| `food_category` | 美食分类表 |
| `food` | 美食信息表 |
| `food_review` | 美食评价表 |
| `food_favorite` | 用户收藏表 |

## 🚀 启动指南 (How to Run)

### 前置要求
- Docker Desktop 已安装并启动
- 确保端口 3000, 8000, 3306, 6379 未被占用

### 一键启动
```bash
# 1. 进入项目目录
cd taskId546

# 2. 构建并启动所有服务
docker compose up --build

# 3. 等待所有服务启动完成 (首次启动约需3-5分钟)
```

### 停止服务
```bash
docker compose down
```

### 清理数据
```bash
docker compose down -v
```

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|------|------|
| 前端界面 | http://localhost:3000 |
| 后端 API | http://localhost:8000/api |
| API 文档 | http://localhost:8000/swagger-ui.html |
| MySQL | localhost:3306 |
| Redis | localhost:6379 |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |

## 📁 项目结构

```
taskId546/
├── docker-compose.yml      # Docker编排配置
├── README.md               # 项目说明文档
├── .gitignore             # Git忽略配置
├── .dockerignore          # Docker忽略配置
├── frontend/              # 前端项目 (Vue2)
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── src/
│       ├── api/           # API接口
│       ├── components/    # 公共组件
│       ├── router/        # 路由配置
│       ├── store/         # Vuex状态管理
│       ├── views/         # 页面视图
│       └── utils/         # 工具函数
├── backend/               # 后端项目 (Spring Boot)
│   ├── Dockerfile
│   ├── settings.xml
│   ├── pom.xml
│   └── src/main/java/com/food/
│       ├── config/        # 配置类
│       ├── controller/    # 控制器
│       ├── service/       # 业务逻辑
│       ├── repository/    # 数据访问
│       ├── entity/        # 实体类
│       └── dto/           # 数据传输对象
└── db/                    # 数据库脚本
    └── init.sql           # 初始化SQL
```

## ✨ 功能特性

### 用户模块
- ✅ 用户注册/登录
- ✅ JWT Token 认证
- ✅ 个人信息管理

### 美食分类
- ✅ 分类列表展示
- ✅ 分类增删改查
- ✅ 分类层级管理

### 美食管理
- ✅ 美食列表 (分页/搜索/筛选)
- ✅ 美食详情展示
- ✅ 美食增删改查
- ✅ 图片上传

### 评价系统
- ✅ 美食评分评价
- ✅ 评价列表展示
- ✅ 评价管理

### 收藏功能
- ✅ 收藏/取消收藏
- ✅ 我的收藏列表

## 🔒 安全机制

- Spring Security 权限控制
- JWT Token 无状态认证
- 密码 BCrypt 加密存储
- XSS/CSRF 防护
- 接口参数校验

## ⚡ 性能优化

- Redis 缓存热点数据
- MyBatis-Plus 分页插件
- 数据库索引优化
- 前端资源 Gzip 压缩
- 图片懒加载

## 📝 API 规范

所有接口遵循 RESTful 规范：

```
GET    /api/foods          # 获取美食列表
POST   /api/foods          # 创建美食
GET    /api/foods/{id}     # 获取美食详情
PUT    /api/foods/{id}     # 更新美食
DELETE /api/foods/{id}     # 删除美食
```

响应格式：
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```
