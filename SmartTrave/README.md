# 闽韵云图 - 后端服务

## 项目简介
"闽韵云图" (Smart Travel Fujian) 的后端服务，基于 Spring Boot 框架构建。该系统为前端提供 RESTful API，支持用户认证、景点信息查询、AI 智能行程规划、评论互动以及站点统计等功能。

本项目集成了 LangChain4j 对接阿里通义千问 (Qwen) 大模型，实现智能化的旅游助手和行程生成功能。

## 技术栈
- **核心框架**: Spring Boot 3.x
- **ORM 框架**: MyBatis-Plus
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **安全认证**: Spring Security + JWT
- **AI 集成**: LangChain4j (DashScope / Qwen)
- **构建工具**: Maven

## 目录结构
```
src/main/java/com/example/smarttrave/
├── common/         # 通用工具类
├── config/         # 配置类 (MyBatis, Security, AI 等)
├── controller/     # 控制器 (API 接口)
├── entity/         # 实体类 (数据库表映射)
├── mapper/         # 数据访问层接口
├── service/        # 业务逻辑层
└── SmartTraveApplication.java # 启动类
```

## 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.8+

## 配置说明
核心配置文件位于 `src/main/resources/application.yml`。

### 数据库配置
请确保本地安装了 MySQL，并创建数据库 `smarttravel`。
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarttravel?...
    username: root
    password: 123456 # 请根据实际情况修改
```

### Redis 配置
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

### AI 模型配置
项目使用阿里云 DashScope (通义千问)。
```yaml
ai:
  api:
    key: sk-xxxxxxxx  # 您需要配置有效的 API Key
```

## 启动流程

### 1. 数据库初始化
确保数据库 `smarttravel` 已创建。本项目可能依赖自动建表或需手动导入 `src/main/resources/sql` 下的脚本（如有）。

### 2. 编译项目
在项目根目录 (`SmartTrave`) 下执行：
```bash
mvn clean install
```

### 3. 运行项目
```bash
mvn spring-boot:run
```
或者在 IDE (IntelliJ IDEA) 中直接运行 `SmartTraveApplication` 类的 `main` 方法。

### 4. 验证
项目启动后，默认运行在 8080 端口。
- API 根地址: `http://localhost:8080/api`

## 主要 API 模块
- **/api/auth**: 用户注册、登录、个人信息管理
- **/api/attractions**: 景点查询与详情
- **/api/plan**: AI 智能行程规划
- **/api/assistant**: AI 旅游助手对话 (支持流式响应)
- **/api/reviews**: 评论管理
- **/api/statistics**: 站点数据统计
