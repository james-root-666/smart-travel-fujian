<template>
  <Layout>
    <div class="plan-page">
      <div class="tech-background"></div>
      <div class="animated-particles"></div>
      <div class="container">
        <div class="page-header">
          <h1 class="page-title">
            <span class="title-icon">🚀</span>
            <span class="title-text">智能行程规划</span>
          </h1>
          <p class="page-subtitle">AI驱动的个性化旅行路线设计</p>
        </div>

        <div class="plan-layout">
          <div class="plan-form-section">
            <div class="form-card tech-card">
              <h3 class="card-title">规划您的行程</h3>
              <el-form :model="form" label-width="100px" class="tech-form">
                <el-form-item label="目的地">
                  <el-input v-model="form.destination" placeholder="例如：厦门" />
                </el-form-item>
                <el-form-item label="出发日期">
                  <el-date-picker
                    v-model="form.startDate"
                    type="date"
                    placeholder="选择日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
                <el-form-item label="旅行天数">
                  <el-input-number v-model="form.days" :min="1" :max="30" />
                </el-form-item>
                <el-form-item label="偏好">
                  <el-checkbox-group v-model="form.preferences">
                    <el-checkbox label="自然风光">自然风光</el-checkbox>
                    <el-checkbox label="历史文化">历史文化</el-checkbox>
                    <el-checkbox label="美食体验">美食体验</el-checkbox>
                    <el-checkbox label="休闲度假">休闲度假</el-checkbox>
                  </el-checkbox-group>
                </el-form-item>
                <el-form-item>
                  <el-button
                    type="primary"
                    size="large"
                    :loading="planning"
                    @click="handlePlan"
                    class="tech-button"
                  >
                    {{ planning ? 'AI正在规划中...' : '开始规划' }}
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <div v-if="plans.length > 0" class="plans-section tech-card">
              <h3 class="card-title">规划方案</h3>
              <div class="plans-list">
                <div
                  v-for="(plan, index) in plans"
                  :key="index"
                  class="plan-item"
                  @click="selectPlan(index)"
                >
                  <div class="plan-number">方案 {{ index + 1 }}</div>
                  <p class="plan-summary">{{ plan.summary || '查看详情' }}</p>
                </div>
              </div>
            </div>
          </div>

          <div class="map-section">
            <div class="map-card tech-card">
              <h3 class="card-title">路线地图</h3>
              <div id="mapContainer" class="map-container">
                <div class="map-placeholder">
                  <span class="map-icon">🗺️</span>
                  <p>选择方案查看地图</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive } from 'vue'
import Layout from '../components/Layout.vue'
import { travelService } from '../services/travelService'
import { ElMessage } from 'element-plus'

const planning = ref(false)
const plans = ref([])
const selectedPlanIndex = ref(-1)

const form = reactive({
  destination: '',
  startDate: '',
  days: 3,
  preferences: []
})

const handlePlan = async () => {
  if (!form.destination || !form.startDate) {
    ElMessage.warning('请填写目的地和出发日期')
    return
  }

  planning.value = true
  try {
    const response = await travelService.planTrip({
      destination: form.destination,
      startDate: form.startDate,
      days: form.days,
      preferences: form.preferences
    })
    
    if (response.plan) {
      const planDetails = JSON.parse(response.plan.planDetails || '{}')
      plans.value = [planDetails]
      ElMessage.success('行程规划成功！')
    }
  } catch (error) {
    ElMessage.error('规划失败：' + (error.message || '请稍后重试'))
  } finally {
    planning.value = false
  }
}

const selectPlan = (index) => {
  selectedPlanIndex.value = index
  // 这里可以加载地图
}
</script>

<style scoped>
.plan-page {
  min-height: calc(100vh - 80px);
  position: relative;
  padding: 3rem 0;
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
    radial-gradient(2px 2px at 60% 70%, rgba(118, 75, 162, 0.8), transparent);
  background-size: 200% 200%;
  animation: particleMove 25s ease infinite;
}

@keyframes particleMove {
  0%, 100% { background-position: 0% 0%, 100% 100%; }
  50% { background-position: 100% 100%, 0% 0%; }
}

.container {
  max-width: 1600px;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 2;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
}

.page-title {
  font-size: 3rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 0.5rem;
  display: inline-flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  font-size: 3.5rem;
  filter: drop-shadow(0 0 15px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.page-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1.2rem;
}

.plan-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
}

.plan-form-section {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.form-card, .map-card {
  padding: 2rem;
}

.card-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.tech-form :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.9);
}

.tech-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(102, 126, 234, 0.3);
}

.tech-form :deep(.el-input__inner) {
  color: rgba(255, 255, 255, 0.9);
}

.map-container {
  height: 500px;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(15, 12, 41, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.map-placeholder {
  text-align: center;
  color: rgba(255, 255, 255, 0.6);
}

.map-icon {
  font-size: 4rem;
  display: block;
  margin-bottom: 1rem;
}

.plans-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.plan-item {
  padding: 1.5rem;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  cursor: pointer;
  transition: all 0.3s;
}

.plan-item:hover {
  background: rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.5);
  transform: translateX(5px);
}

.plan-number {
  font-weight: 600;
  color: #667eea;
  margin-bottom: 0.5rem;
}

.plan-summary {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
}

@media (max-width: 1024px) {
  .container {
    padding: 0 1.5rem;
  }
  .plan-layout {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .map-container {
    height: 400px;
  }
}

@media (max-width: 768px) {
  .plan-page {
    padding: 2rem 0;
  }
  .container {
    padding: 0 1rem;
  }
  .page-header {
    margin-bottom: 2rem;
  }
  .page-title {
    font-size: 2rem;
  }
  .title-icon {
    font-size: 2.5rem;
  }
  .page-subtitle {
    font-size: 1rem;
  }
  .form-card, .map-card {
    padding: 1.5rem;
  }
  .card-title {
    font-size: 1.2rem;
    margin-bottom: 1rem;
  }
  .map-container {
    height: 300px;
  }
  .plan-item {
    padding: 1rem;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 1.5rem;
    flex-direction: column;
  }
  .form-card, .map-card {
    padding: 1rem;
  }
  .tech-form :deep(.el-form-item) {
    margin-bottom: 1rem;
  }
  .tech-form :deep(.el-form-item__label) {
    font-size: 0.9rem;
    margin-bottom: 0.5rem;
  }
}
</style>
