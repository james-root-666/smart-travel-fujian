# 闽韵云图 - 智慧旅游平台

基于 AI 技术的福建省智能旅游规划平台。本系统提供个性化旅游推荐、AI 智能行程规划和交互式旅游助手等功能。

## 🌟 核心功能

- **景点探索**：浏览和搜索福建各大景点，查看详细信息
- **AI 行程规划**：根据用户偏好自动生成个性化多日游路线
- **智能助手**：实时 AI 对话，解答旅游相关问题和推荐
- **用户评论**：分享和阅读旅游体验与评价
- **数据统计**：查看热门目的地和旅游趋势

## 🏗️ 系统架构

本项目由三个主要部分组成：

- **前端**：Vue 3 + Vite + Element Plus
- **后端**：Spring Boot + MyBatis-Plus + LangChain4j
- **基础设施**：MySQL + Redis + Docker

## 🛠️ 技术栈

### 前端技术
- Vue 3 (Composition API)
- Vite
- Element Plus
- Vue Router 4
- Pinia
- Axios

### 后端技术
- Spring Boot 3.x
- MyBatis-Plus
- Spring Security + JWT
- LangChain4j (阿里通义千问)
- MySQL 8.0
- Redis

## 📋 环境要求

- Docker & Docker Compose（推荐）
- 或手动安装：
  - JDK 17+
  - Node.js 16+
  - MySQL 8.0+
  - Redis 6.0+
  - Maven 3.8+

## 🚀 快速开始

### 方式一：Docker Compose（推荐）

1. 克隆项目
```bash
git clone <repository-url>
cd <project-directory>
```

2. 配置 AI API Key
编辑 `SmartTrave/src/main/resources/application.yml`，设置阿里云 DashScope API 密钥：
```yaml
ai:
  api:
    key: sk-xxxxxxxx  # 替换为您的 API Key
```

3. 启动所有服务
```bash
docker-compose up -d
```

4. 访问应用
- 前端：http://localhost
- 后端 API：http://localhost:8080/api

### 方式二：手动部署

#### 后端部署

1. 进入后端目录
```bash
cd SmartTrave
```

2. 在 `src/main/resources/application.yml` 中配置数据库和 Redis

3. 编译并运行
```bash
mvn clean install
mvn spring-boot:run
```

后端将运行在 http://localhost:8080

#### 前端部署

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

前端将运行在 http://localhost:5173

## 📁 项目结构

```
.
├── frontend/                 # Vue 3 前端应用
│   ├── src/
│   │   ├── components/      # 可复用组件
│   │   ├── views/           # 页面视图
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # Pinia 状态管理
│   │   └── services/        # API 服务
│   └── package.json
├── SmartTrave/              # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/example/smarttrave/
│   │       ├── config/      # 配置类
│   │       ├── controller/  # REST 控制器
│   │       ├── entity/      # 数据库实体
│   │       ├── mapper/      # MyBatis 映射器
│   │       └── service/     # 业务逻辑
│   └── pom.xml
└── docker-compose.yml       # Docker 编排配置
```

## 🔑 API 接口

- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `GET /api/attractions` - 获取景点列表
- `GET /api/attractions/{id}` - 获取景点详情
- `POST /api/plan/generate` - 生成 AI 旅游计划
- `POST /api/assistant/chat` - AI 助手对话（流式响应）
- `POST /api/reviews` - 提交评论
- `GET /api/statistics` - 获取站点统计数据

## 🔧 配置说明

### 后端配置

编辑 `SmartTrave/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarttravel
    username: root
    password: 你的密码
  data:
    redis:
      host: localhost
      port: 6379

ai:
  api:
    key: 你的_dashscope_api_密钥
```

### 前端配置

编辑 `frontend/src/config/index.js` 或 `frontend/src/services/api.js` 配置后端 API 地址。

## 📦 生产环境构建

### 前端构建
```bash
cd frontend
npm run build
```

### 后端构建
```bash
cd SmartTrave
mvn clean package
```

## 🐳 Docker 部署

项目包含 Docker 配置，便于快速部署：

```bash
docker-compose up -d
```

这将启动：
- 前端（Nginx）- 端口 80
- 后端（Spring Boot）- 端口 8080
- MySQL - 端口 3306
- Redis - 端口 6379

## 📝 许可证

本项目仅用于教育和演示目的。

## 👥 贡献者

作为"闽韵云图"智慧旅游项目的一部分开发。

## 📧 联系方式

如有问题或需要支持，请在仓库中提交 issue。
