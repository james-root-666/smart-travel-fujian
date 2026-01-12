# 闽韵云图 - 前端项目

## 项目简介
"闽韵云图" (Smart Travel Fujian) 的前端用户界面，基于 Vue 3 + Vite + Element Plus 构建。项目采用现代化的科技感深色主题设计，提供流畅的交互体验，包含景点探索、AI 行程规划、智能助手对话等核心功能。

## 技术栈
- **框架**: Vue 3 (Composition API)
- **构建工具**: Vite
- **UI 组件库**: Element Plus
- **路由管理**: Vue Router 4
- **状态管理**: Pinia
- **HTTP 请求**: Axios
- **CSS 预处理**: SCSS / CSS

## 目录结构
```
frontend/
├── src/
│   ├── components/     # 公共组件
│   ├── views/          # 页面视图 (Home, Explore, Plan, Assistant 等)
│   ├── router/         # 路由配置
│   ├── stores/         # Pinia 状态管理
│   ├── services/       # API 封装
│   ├── App.vue         # 根组件
│   └── main.js         # 入口文件
├── public/             # 静态资源
└── vite.config.js      # Vite 配置
```

## 环境要求
- Node.js >= 16.0
- npm >= 8.0

## 启动流程

### 1. 进入项目目录
```bash
cd frontend
```

### 2. 安装依赖
```bash
npm install
```

### 3. 开发模式运行
```bash
npm run dev
```
启动后访问: `http://localhost:5173`

### 4. 生产环境构建
```bash
npm run build
```
构建产物将输出到 `dist` 目录。

## 配置说明

### 后端接口地址
在 `src/services/travelService.js` (或相关配置文件) 中配置后端 API 地址。
默认配置为: `http://localhost:8080/api`

如果后端运行在不同端口或地址，请相应修改。

## 功能模块
1.  **首页**: 数据看板、热门推荐。
2.  **景区探索**: 如果福建各大景点的检索与详情展示。
3.  **行程规划**: 利用 AI 根据用户偏好自动生成多日游路线。
4.  **智能助手**: 实时 AI 对话，解答旅游疑问。
5.  **个人中心**: 用户资料管理。
