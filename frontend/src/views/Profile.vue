<template>
  <Layout>
    <div class="profile-page">
      <div class="tech-background"></div>
      <div class="animated-particles"></div>
      <div class="profile-container">
        <div class="profile-card tech-card">
          <div class="card-header">
            <h1 class="title">
              <span class="title-icon">👤</span>
              修改资料
            </h1>
            <p class="subtitle">更新您的个人信息</p>
          </div>
          
          <el-form :model="form" :rules="rules" ref="formRef" class="profile-form" label-width="80px">
            <el-form-item prop="username" label="用户名">
              <el-input
                v-model="form.username"
                placeholder="请输入新用户名"
                size="large"
                class="tech-input"
                prefix-icon="User"
              />
            </el-form-item>
            
            <el-form-item prop="email" label="邮箱">
              <el-input
                v-model="form.email"
                placeholder="请输入新邮箱"
                size="large"
                class="tech-input"
                prefix-icon="Message"
              />
            </el-form-item>
            
            <el-form-item prop="password" label="新密码">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="留空则不修改密码"
                size="large"
                class="tech-input"
                prefix-icon="Lock"
                show-password
              />
            </el-form-item>
            
            <el-form-item prop="confirmPassword" label="确认密码">
              <el-input
                v-model="form.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                size="large"
                class="tech-input"
                prefix-icon="Lock"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <div class="button-group">
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  @click="handleSubmit"
                  class="tech-button submit-btn"
                >
                  {{ loading ? '保存中...' : '保存修改' }}
                </el-button>
                <el-button
                  size="large"
                  @click="handleCancel"
                  class="tech-button cancel-btn"
                >
                  取消
                </el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { travelService } from '../services/travelService'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '../components/Layout.vue'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 自定义密码匹配验证
const validateConfirmPassword = (rule, value, callback) => {
  // 如果填写了新密码，则确认密码必须匹配
  if (form.password && form.password.length > 0) {
    if (!value) {
      callback(new Error('请确认新密码'))
    } else if (value !== form.password) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应为2-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { min: 6, message: '密码长度至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

onMounted(() => {
  // 初始化表单数据为当前用户信息
  if (authStore.user) {
    form.username = authStore.user.username || ''
    form.email = authStore.user.email || ''
  }
})

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await travelService.updateProfile({
          username: form.username,
          email: form.email,
          password: form.password || null
        })
        
        if (response.passwordChanged) {
          // 密码改变，需要重新登录
          await ElMessageBox.alert(
            '密码已修改，请使用新密码重新登录',
            '提示',
            {
              confirmButtonText: '去登录',
              type: 'success'
            }
          )
          authStore.logout()
          router.push('/login')
        } else {
          // 更新本地用户信息并持久化
          authStore.setUser(response.user)
          ElMessage.success('资料更新成功')
          router.push('/home')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.error || '更新失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleCancel = () => {
  router.back()
}
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 80px);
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

.profile-container {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 500px;
}

.profile-card {
  padding: 3rem;
  background: rgba(15, 12, 41, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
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
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.title-icon {
  font-size: 2.5rem;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.8));
}

.subtitle {
  color: rgba(255, 255, 255, 0.7);
  font-size: 1rem;
}

.profile-form {
  margin-top: 2rem;
}

.profile-form :deep(.el-form-item) {
  margin-bottom: 1.5rem;
}

.profile-form :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8) !important;
  font-weight: 500;
  width: 80px !important;
  text-align: right;
  padding-right: 12px;
}

.tech-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  box-shadow: none !important;
  border-radius: 8px !important;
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

.button-group {
  display: flex;
  gap: 1rem;
  width: 100%;
}

.submit-btn {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4) !important;
}

.cancel-btn {
  flex: 1;
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  color: rgba(255, 255, 255, 0.8) !important;
}

.cancel-btn:hover {
  background: rgba(255, 255, 255, 0.2) !important;
  border-color: rgba(255, 255, 255, 0.3) !important;
}

@media (max-width: 768px) {
  .profile-page {
    padding: 1rem;
  }
  .profile-container {
    max-width: 100%;
  }
  .profile-card {
    padding: 2rem 1.5rem;
  }
  .title {
    font-size: 2rem;
  }
  .title-icon {
    font-size: 2rem;
  }
  
  /* 移动端表单标签顶部对齐 */
  .profile-form :deep(.el-form-item) {
    flex-direction: column;
    align-items: stretch;
  }
  
  .profile-form :deep(.el-form-item__label) {
    width: auto !important;
    text-align: left;
    padding-bottom: 8px;
  }
  
  .profile-form :deep(.el-form-item__content) {
    margin-left: 0 !important;
  }
  
  .button-group {
    flex-direction: column;
    gap: 1rem;
    width: 100%;
  }
  
  .submit-btn,
  .cancel-btn {
    width: 100% !important;
    flex: none !important;
    margin: 0 !important;
  }
}
</style>
