# 闽韵云图 - 前端

智能福建旅游服务平台前端项目，基于 Vue 3 + Element Plus 构建。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Vue Router** - 官方路由管理器
- **Pinia** - 状态管理库
- **Element Plus** - Vue 3 UI 组件库
- **Axios** - HTTP 请求库

## 项目结构

```
frontend/
├── src/
│   ├── components/     # 公共组件
│   │   └── Layout.vue  # 页面布局组件
│   ├── views/          # 页面视图
│   │   ├── Home.vue    # 首页
│   │   ├── Login.vue   # 登录页
│   │   ├── Register.vue# 注册页
│   │   ├── Explore.vue # 景区探索
│   │   ├── Plan.vue    # 行程规划
│   │   ├── Assistant.vue # 智能助手
│   │   └── Profile.vue # 个人资料
│   ├── router/         # 路由配置
│   ├── stores/         # Pinia 状态管理
│   │   └── auth.js     # 用户认证状态
│   ├── services/       # API 服务
│   │   └── travelService.js # 旅游相关 API
│   ├── App.vue         # 根组件
│   └── main.js         # 入口文件
├── public/             # 静态资源
├── package.json        # 项目依赖
└── vite.config.js      # Vite 配置
```

## 功能模块

### 1. 用户认证
- 用户注册/登录
- JWT Token 认证
- 个人资料修改

### 2. 首页 (Home)
- 欢迎信息展示
- 实时统计数据（热门景点、活跃用户、行程规划、AI咨询）
- 热门推荐轮播
- 今日推荐景点
- 快捷功能入口

### 3. 景区探索 (Explore)
- 景点列表展示
- 景点搜索功能
- 景点详情弹窗
- 响应式卡片布局

### 4. 行程规划 (Plan)
- AI 智能行程规划
- 目的地选择
- 日期和天数设置
- 偏好选择（自然风光、历史文化、美食体验、休闲度假）
- 预算范围设置
- 行程结果展示（含地图路线）

### 5. 智能助手 (Assistant)
- AI 对话交互
- 流式响应输出
- 聊天历史记录
- 快捷提问建议
- 清除聊天记录

### 6. 个人资料 (Profile)
- 修改用户名
- 修改邮箱
- 修改密码

## 安装与运行

### 环境要求
- Node.js >= 16.0
- npm >= 8.0

### 安装依赖
```bash
cd frontend
npm install
```

### 开发模式运行
```bash
npm run dev
```
访问 http://localhost:5173

### 生产构建
```bash
npm run build
```

## 配置说明

### API 地址配置
在 `src/services/travelService.js` 中配置后端 API 地址：
```javascript
const api = axios.create({
  baseURL: 'http://localhost:8080/api'
})
```

## 响应式设计

项目支持多种设备尺寸：
- **桌面端**: > 1024px
- **平板端**: 768px - 1024px
- **移动端**: < 768px

移动端特性：
- 汉堡菜单导航
- 触摸友好的交互
- 自适应布局

## 主题风格

采用科技感深色主题：
- 主色调：紫蓝渐变 (#667eea → #764ba2)
- 背景色：深紫色 (#0f0c29 → #302b63 → #24243e)
- 毛玻璃效果
- 动态粒子背景
- 悬浮光效动画
