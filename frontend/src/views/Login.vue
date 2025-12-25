<template>
  <div class="login-page">
    <div class="tech-background"></div>
    <div class="animated-particles"></div>
    <div class="login-container">
      <div class="login-card tech-card">
        <div class="card-header">
          <h1 class="title">
            <span class="title-icon">🔐</span>
            登录
          </h1>
          <p class="subtitle">欢迎回到闽韵云图</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
              class="tech-input"
              prefix-icon="User"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              class="tech-input"
              prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="tech-button w-full"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="footer-links">
          <span>还没有账号？</span>
          <router-link to="/register" class="link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const result = await authStore.login(form.username, form.password)
        if (result.success) {
          ElMessage.success('登录成功')
          router.push('/home')
        } else {
          ElMessage.error(result.error || '登录失败')
        }
      } catch (error) {
        ElMessage.error('登录失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 2rem;
}

.tech-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: 
    radial-gradient(circle at 20% 50%, rgba(102, 126, 234, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.3) 0%, transparent 50%),
    linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  z-index: 0;
}

.animated-particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
  background-image: 
    radial-gradient(2px 2px at 20% 30%, rgba(102, 126, 234, 0.8), transparent),
    radial-gradient(2px 2px at 60% 70%, rgba(118, 75, 162, 0.8), transparent),
    radial-gradient(1px 1px at 50% 50%, rgba(79, 172, 254, 0.8), transparent);
  background-size: 200% 200%;
  animation: particleMove 25s ease infinite;
}

@keyframes particleMove {
  0%, 100% { background-position: 0% 0%, 100% 100%, 50% 50%; }
  50% { background-position: 100% 100%, 0% 0%, 30% 70%; }
}

.login-container {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 450px;
}

.login-card {
  padding: 3rem;
  background: rgba(15, 12, 41, 0.8);
  backdrop-filter: blur(20px);
}

.card-header {
  text-align: center;
  margin-bottom: 2rem;
}

.title {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.title-icon {
  font-size: 2.5rem;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.8));
}

.subtitle {
  color: rgba(255, 255, 255, 0.7);
  font-size: 1rem;
}

.login-form {
  margin-top: 2rem;
}

.tech-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  box-shadow: none !important;
}

.tech-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(102, 126, 234, 0.5) !important;
}

.tech-input :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(102, 126, 234, 0.8) !important;
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.3) !important;
}

.tech-input :deep(.el-input__inner) {
  color: rgba(255, 255, 255, 0.9) !important;
}

.w-full {
  width: 100%;
}

.footer-links {
  text-align: center;
  margin-top: 1.5rem;
  color: rgba(255, 255, 255, 0.7);
}

.link {
  color: #667eea;
  text-decoration: none;
  margin-left: 0.5rem;
  transition: all 0.3s;
}

.link:hover {
  color: #f093fb;
  text-shadow: 0 0 10px rgba(102, 126, 234, 0.5);
}

@media (max-width: 768px) {
  .login-page {
    padding: 1rem;
    align-items: flex-start;
    padding-top: 3rem;
  }
  .login-container {
    max-width: 100%;
  }
  .login-card {
    padding: 2rem 1.5rem;
  }
  .title {
    font-size: 2rem;
  }
  .title-icon {
    font-size: 2rem;
  }
  .subtitle {
    font-size: 0.9rem;
  }
}

@media (max-width: 480px) {
  .login-page {
    padding: 0.5rem;
    padding-top: 2rem;
  }
  .login-card {
    padding: 1.5rem 1rem;
  }
  .title {
    font-size: 1.8rem;
    flex-direction: column;
    gap: 0.5rem;
  }
  .card-header {
    margin-bottom: 1.5rem;
  }
}
</style>
