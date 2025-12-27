# 闽韵云图 - 后端

智能福建旅游服务平台后端项目，基于 Spring Boot + MyBatis-Plus + SpringSecurity + Redis + LangChain4j 构建。

## 技术栈

- **Spring Boot 3.x** - Java 应用框架
- **MyBatis-Plus** - ORM 增强工具
- **MySQL** - 关系型数据库
- **SpringSecurity+JWT** - 用户认证
- **Redis** - 缓存Ai对话上下文
- **LangChain4j** - AI 大语言模型集成
- **阿里云 DashScope** - AI 模型服务（通义千问）

## 项目结构

```
SmartTrave/
├── src/main/java/com/example/smarttrave/
│   ├── config/              # 配置类
│   │   ├── LangChain4jConfig.java   # AI 模型配置
│   │   ├── SecurityConfig.java      # 安全配置
│   │   └── WebConfig.java           # Web 配置
│   ├── controller/          # 控制器层
│   │   ├── AuthController.java      # 认证接口
│   │   ├── AttractionController.java# 景点接口
│   │   ├── PlanController.java      # 行程规划接口
│   │   ├── AssistantController.java # AI 助手接口
│   │   ├── RecommendationController.java # 推荐接口
│   │   └── SiteStatisticsController.java # 统计接口
│   ├── service/             # 服务层
│   │   ├── AuthService.java         # 认证服务
│   │   ├── AttractionService.java   # 景点服务
│   │   ├── PlanService.java         # 行程规划服务
│   │   ├── AssistantService.java    # AI 助手服务
│   │   ├── ChatService.java         # 聊天服务
│   │   └── SiteStatisticsService.java # 统计服务
│   ├── entity/              # 实体类
│   │   ├── User.java
│   │   ├── Attraction.java
│   │   ├── TripPlan.java
│   │   ├── ChatMessage.java
│   │   └── SiteStatistics.java
│   ├── mapper/              # MyBatis Mapper
│   └── util/                # 工具类
│       └── JwtUtil.java     # JWT 工具
├── src/main/resources/
│   ├── application.yml      # 应用配置
│   └── sql/                 # SQL 脚本
│       └── schema.sql       # 表结构
└── pom.xml                  # Maven 依赖
```

## API 接口

### 认证接口 `/api/auth`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /register | 用户注册 |
| POST | /login | 用户登录 |
| PUT | /profile | 修改个人资料 |

### 景点接口 `/api/attractions`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | / | 获取所有景点 |
| GET | /{id} | 获取景点详情 |
| GET | /search?keyword= | 搜索景点 |

### 行程规划接口 `/api/plan`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /generate | 生成行程规划（AI） |
| GET | /history | 获取历史规划 |

### AI 助手接口 `/api/assistant`
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /chat | 发送消息（普通响应） |
| POST | /chat/stream | 发送消息（流式响应） |
| GET | /history | 获取聊天历史 |
| DELETE | /history | 清除聊天记录 |

### 推荐接口 `/api/recommendations`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | / | 获取首页推荐 |

### 统计接口 `/api/statistics`
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | / | 获取网站统计数据 |

## 数据库设计

### users 用户表
- id, username, password, email, created_at, updated_at

### attractions 景点表
- id, name, location, description, image, details, latitude, longitude

### trip_plans 行程规划表
- id, user_id, destination, start_date, days, preferences, plan_details, created_at

### chat_messages 聊天消息表
- id, user_id, message, response, created_at

### site_statistics 统计表
- id, stat_key, stat_value, description, updated_at

## 安装与运行

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+

### 数据库配置

1. 创建数据库并执行 SQL 脚本：
```sql
-- 执行 src/main/resources/sql/fujian_attractions.sql
```

2. 修改 `application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarttravel
    username: your_username
    password: your_password
```

### AI 配置

在 `application.yml` 中配置阿里云 DashScope API Key：
```yaml
dashscope:
  api-key: your_api_key
```

### 运行项目

```bash
cd SmartTrave
mvn spring-boot:run
```

或使用 IDE 运行 `SmartTravelApplication.java`

服务启动后访问 http://localhost:8080

## AI 功能说明

### 行程规划 AI
- 根据用户输入的目的地、天数、偏好生成个性化行程
- 返回 JSON 格式的结构化数据
- 包含景点列表、每日行程、注意事项等

### 智能助手 AI
- 支持关于福建旅游的任何问题
- 流式响应，实时输出
- 保持上下文记忆，支持多轮对话

## 安全配置

- JWT Token 有效期：24 小时
- 密码加密：BCrypt
- CORS 跨域配置：允许前端域名访问
