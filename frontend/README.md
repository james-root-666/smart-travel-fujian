# 智游福建 - 前端项目

Vue 3 + Element Plus + 科技感UI设计

## 技术栈

- Vue 3 (Composition API)
- Vue Router 4
- Pinia (状态管理)
- Element Plus (UI组件库)
- Axios (HTTP客户端)
- Vite (构建工具)

## 安装依赖

```bash
npm install
```

## 开发运行

```bash
npm run dev
```

应用将在 `http://localhost:5173` 启动

## 构建生产版本

```bash
npm run build
```

## 预览生产构建

```bash
npm run preview
```

## 项目结构

```
src/
├── components/      # 公共组件
│   └── Layout.vue   # 布局组件（导航栏）
├── views/           # 页面组件
│   ├── Landing.vue  # 首页（未登录）
│   ├── Login.vue    # 登录页
│   ├── Register.vue # 注册页
│   ├── Home.vue     # 首页（已登录）
│   ├── Explore.vue  # 景区探索
│   ├── Plan.vue     # 行程规划
│   └── Assistant.vue # 智能助手
├── router/          # 路由配置
├── stores/          # Pinia状态管理
├── services/        # API服务
│   ├── api.js       # Axios配置
│   └── travelService.js # 业务API
├── style.css        # 全局样式
└── main.js          # 入口文件
```

## 设计特色

- 深色科技感主题
- 渐变文字效果
- 玻璃态（Glassmorphism）设计
- 动态粒子背景
- 流畅的动画效果
- 响应式布局

## API配置

前端通过代理连接到后端API，配置在 `vite.config.js` 中：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

确保后端服务运行在 `http://localhost:8080`
