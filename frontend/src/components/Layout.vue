<template>
  <div class="layout">
    <header class="header">
      <div class="header-background"></div>
      <div class="container">
        <div class="logo">
          <router-link to="/home" class="logo-link">
            <span class="logo-icon">🚀</span>
            <h2 class="logo-text">闽韵云图</h2>
            <span class="logo-glow"></span>
          </router-link>
        </div>
        <nav class="nav">
          <router-link to="/home" class="nav-link">
            <span class="nav-icon">🏠</span>
            <span class="nav-text">首页</span>
            <span class="nav-indicator"></span>
          </router-link>
          <router-link to="/explore" class="nav-link">
            <span class="nav-icon">🗺️</span>
            <span class="nav-text">景区探索</span>
            <span class="nav-indicator"></span>
          </router-link>
          <router-link to="/plan" class="nav-link">
            <span class="nav-icon">📅</span>
            <span class="nav-text">行程规划</span>
            <span class="nav-indicator"></span>
          </router-link>
          <router-link to="/assistant" class="nav-link">
            <span class="nav-icon">🤖</span>
            <span class="nav-text">智能助手</span>
            <span class="nav-indicator"></span>
          </router-link>
        </nav>
        <div class="user-info">
          <el-dropdown @command="handleCommand" class="tech-dropdown">
            <span class="user-name">
              <span class="user-avatar">👤</span>
              <span class="user-text">{{ authStore.user?.username || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu class="tech-dropdown-menu">
                <el-dropdown-item command="profile" class="tech-dropdown-item">
                  <span class="menu-icon">✏️</span>
                  <span>修改资料</span>
                </el-dropdown-item>
                <el-dropdown-item command="logout" class="tech-dropdown-item">
                  <span class="logout-icon">🚪</span>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <main class="main">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    authStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 80px;
  overflow: hidden;
}

.header-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(15, 12, 41, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 
    0 4px 30px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.header-background::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.8), 
    rgba(118, 75, 162, 0.8), 
    transparent);
  animation: shimmer 3s ease-in-out infinite;
}

@keyframes shimmer {
  0%, 100% { transform: translateX(-100%); }
  50% { transform: translateX(100%); }
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 2rem;
}

.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 80px;
  position: relative;
  z-index: 1;
}

.logo-link {
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  position: relative;
  transition: all 0.3s ease;
}

.logo-link:hover {
  transform: scale(1.05);
}

.logo-icon {
  font-size: 2rem;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-5px); }
}

.logo-text {
  font-size: 1.6rem;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  position: relative;
  animation: titleGlow 3s ease-in-out infinite;
}

@keyframes titleGlow {
  0%, 100% { filter: drop-shadow(0 0 5px rgba(102, 126, 234, 0.5)); }
  50% { filter: drop-shadow(0 0 15px rgba(102, 126, 234, 0.8)); }
}

.nav {
  display: flex;
  gap: 0.5rem;
  flex: 1;
  justify-content: center;
  align-items: center;
}

.nav-link {
  position: relative;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  font-weight: 500;
  padding: 0.8rem 1.5rem;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  display: flex;
  align-items: center;
  gap: 0.5rem;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid transparent;
}

.nav-link:hover {
  color: #fff;
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.nav-link.router-link-active {
  color: #fff;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
  border-color: rgba(102, 126, 234, 0.6);
  box-shadow: 
    0 4px 15px rgba(102, 126, 234, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.nav-link.router-link-active .nav-indicator {
  opacity: 1;
  transform: scaleX(1);
}

.nav-icon {
  font-size: 1.2rem;
  filter: drop-shadow(0 0 5px rgba(102, 126, 234, 0.5));
  transition: transform 0.3s;
}

.nav-link:hover .nav-icon {
  transform: scale(1.2) rotate(5deg);
}

.nav-indicator {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: linear-gradient(90deg, #667eea, #764ba2);
  opacity: 0;
  transform: scaleX(0);
  transition: all 0.3s ease;
  border-radius: 0 0 12px 12px;
}

.user-name {
  cursor: pointer;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.6rem 1.2rem;
  border-radius: 25px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.user-name:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.user-avatar {
  font-size: 1.3rem;
  filter: drop-shadow(0 0 5px rgba(102, 126, 234, 0.5));
}

.dropdown-icon {
  transition: transform 0.3s;
}

.user-name:hover .dropdown-icon {
  transform: rotate(180deg);
}

.tech-dropdown-menu {
  background: rgba(15, 12, 41, 0.95) !important;
  backdrop-filter: blur(20px) !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  border-radius: 16px !important;
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.4),
    0 0 20px rgba(102, 126, 234, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.1) !important;
  padding: 0.8rem !important;
  min-width: 160px !important;
  overflow: hidden !important;
}

.tech-dropdown-menu::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.8), 
    rgba(118, 75, 162, 0.8), 
    transparent);
}

.tech-dropdown-item {
  color: rgba(255, 255, 255, 0.85) !important;
  border-radius: 10px !important;
  padding: 0.9rem 1.2rem !important;
  display: flex !important;
  align-items: center !important;
  gap: 0.8rem !important;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275) !important;
  position: relative !important;
  overflow: hidden !important;
  margin-bottom: 0.3rem !important;
}

.tech-dropdown-item:last-child {
  margin-bottom: 0 !important;
}

.tech-dropdown-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 3px;
  height: 100%;
  background: linear-gradient(180deg, #667eea, #764ba2);
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 0 3px 3px 0;
}

.tech-dropdown-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.25), rgba(118, 75, 162, 0.15)) !important;
  color: #fff !important;
  transform: translateX(5px) !important;
  box-shadow: 0 2px 10px rgba(102, 126, 234, 0.2) !important;
}

.tech-dropdown-item:hover::before {
  opacity: 1;
}

.menu-icon, .logout-icon {
  font-size: 1.2rem;
  filter: drop-shadow(0 0 3px rgba(102, 126, 234, 0.5));
  transition: transform 0.3s ease, filter 0.3s ease;
}

.tech-dropdown-item:hover .menu-icon,
.tech-dropdown-item:hover .logout-icon {
  transform: scale(1.15);
  filter: drop-shadow(0 0 8px rgba(102, 126, 234, 0.8));
}

.main {
  flex: 1;
  padding: 0;
}

@media (max-width: 1024px) {
  .nav {
    gap: 0.3rem;
  }

  .nav-link {
    padding: 0.6rem 1rem;
    font-size: 0.9rem;
  }

  .nav-text {
    display: none;
  }

  .nav-icon {
    font-size: 1.5rem;
  }
}

@media (max-width: 768px) {
  .header .container {
    padding: 0 1rem;
  }

  .nav {
    display: none;
  }

  .logo-text {
    font-size: 1.3rem;
  }

  .logo-icon {
    font-size: 1.5rem;
  }

  .user-name {
    padding: 0.5rem 1rem;
  }

  .user-text {
    display: none;
  }
}
</style>

<!-- 全局样式 - 下拉菜单渲染在 body 下，需要全局样式 -->
<style>
.tech-dropdown-menu.el-dropdown-menu,
.el-popper.el-dropdown__popper .tech-dropdown-menu,
.el-dropdown-menu.tech-dropdown-menu {
  background: rgba(15, 12, 41, 0.98) !important;
  backdrop-filter: blur(20px) !important;
  border: none !important;
  border-color: transparent !important;
  outline: none !important;
  border-radius: 16px !important;
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.5),
    0 0 30px rgba(102, 126, 234, 0.2) !important;
  padding: 0.8rem !important;
  min-width: 160px !important;
  overflow: visible !important;
  position: relative;
}

/* 覆盖 popper 的边框 */
.el-popper.el-dropdown__popper {
  border: none !important;
  border-color: transparent !important;
  background: transparent !important;
}

.el-popper.el-dropdown__popper .el-popper__arrow {
  display: none !important;
}

.tech-dropdown-menu.el-dropdown-menu::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.8), 
    rgba(118, 75, 162, 0.8), 
    transparent);
  border-radius: 16px 16px 0 0;
}

.tech-dropdown-menu .el-dropdown-menu__item {
  color: rgba(255, 255, 255, 0.85) !important;
  border-radius: 10px !important;
  padding: 0.9rem 1.2rem !important;
  display: flex !important;
  align-items: center !important;
  gap: 0.8rem !important;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275) !important;
  position: relative !important;
  overflow: hidden !important;
  margin-bottom: 0.3rem !important;
  background: transparent !important;
}

.tech-dropdown-menu .el-dropdown-menu__item:last-child {
  margin-bottom: 0 !important;
}

.tech-dropdown-menu .el-dropdown-menu__item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 3px;
  height: 100%;
  background: linear-gradient(180deg, #667eea, #764ba2);
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 0 3px 3px 0;
}

.tech-dropdown-menu .el-dropdown-menu__item:hover,
.tech-dropdown-menu .el-dropdown-menu__item:focus {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.2)) !important;
  color: #fff !important;
  transform: translateX(5px);
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.25);
}

.tech-dropdown-menu .el-dropdown-menu__item:hover::before {
  opacity: 1;
}

.tech-dropdown-menu .menu-icon,
.tech-dropdown-menu .logout-icon {
  font-size: 1.2rem;
  filter: drop-shadow(0 0 3px rgba(102, 126, 234, 0.5));
  transition: transform 0.3s ease, filter 0.3s ease;
}

.tech-dropdown-menu .el-dropdown-menu__item:hover .menu-icon,
.tech-dropdown-menu .el-dropdown-menu__item:hover .logout-icon {
  transform: scale(1.2);
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.9));
}
</style>
