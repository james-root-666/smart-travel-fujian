<template>
  <Layout>
    <div class="home-page">
      <div class="tech-background"></div>
      <div class="animated-particles"></div>
      <div class="container">
        <div class="welcome-section">
          <h1 class="welcome-title">
            <span class="title-icon">👋</span>
            <span class="title-text">欢迎回来，{{ authStore.user?.username }}！</span>
          </h1>
          <p class="welcome-subtitle">开始规划您的福建之旅吧</p>
        </div>

        <!-- 实时统计数据 -->
        <div class="stats-section">
          <div class="stats-grid">
            <div class="stat-card tech-card" v-for="(stat, index) in stats" :key="index">
              <div class="stat-icon">{{ stat.icon }}</div>
              <div class="stat-content">
                <div class="stat-value">
                  <span class="stat-number" :data-target="stat.value">{{ stat.value }}</span>
                  <span class="stat-unit">{{ stat.unit }}</span>
                </div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
              <div class="stat-glow"></div>
            </div>
          </div>
        </div>

        <!-- 热门推荐轮播 -->
        <div class="hot-recommendations tech-card">
          <div class="section-header">
            <h2 class="section-title">
              <span class="section-icon">🔥</span>
              <span>热门推荐</span>
            </h2>
            <div class="carousel-indicators">
              <span 
                v-for="(item, index) in hotRecommendations" 
                :key="index"
                class="indicator"
                :class="{ active: currentRecommendation === index }"
                @click="currentRecommendation = index"
              ></span>
            </div>
          </div>
          <div class="carousel-container">
            <div 
              class="carousel-track"
              :style="{ transform: `translateX(-${currentRecommendation * 100}%)` }"
            >
              <div 
                v-for="(item, index) in hotRecommendations" 
                :key="index"
                class="carousel-item"
              >
                <div class="recommendation-card">
                  <div class="recommendation-image">
                    <img v-if="item.image" :src="item.image" :alt="item.title" class="bg-image" />
                    <div v-else class="image-placeholder">{{ item.icon }}</div>
                    <div class="image-overlay"></div>
                  </div>
                  <div class="recommendation-content">
                    <h3 class="recommendation-title">{{ item.title }}</h3>
                    <p class="recommendation-desc">{{ item.description }}</p>
                    <div class="recommendation-tags">
                      <span class="tag" v-for="tag in item.tags" :key="tag">{{ tag }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 今日推荐 -->
        <div class="today-recommendation tech-card">
          <div class="recommendation-header">
            <div class="date-badge">
              <span class="date-icon">📅</span>
              <span class="date-text">{{ todayDate }}</span>
            </div>
            <h2 class="section-title">
              <span class="section-icon">⭐</span>
              <span>今日推荐</span>
            </h2>
          </div>
          <div class="today-content">
            <div class="today-card">
              <div class="today-image-wrapper" v-if="todayRecommendation.image">
                <img :src="todayRecommendation.image" :alt="todayRecommendation.title" class="today-bg-image" />
              </div>
              <div v-else class="today-icon">{{ todayRecommendation.icon || '🏔️' }}</div>
              <div class="today-info">
                <h3>{{ todayRecommendation.title }}</h3>
                <p>{{ todayRecommendation.description }}</p>
                <div class="today-stats">
                  <span class="stat-badge">
                    <span class="badge-icon">👥</span>
                    <span>{{ todayRecommendation.visitors }}+ 游客</span>
                  </span>
                  <span class="stat-badge">
                    <span class="badge-icon">⭐</span>
                    <span>{{ todayRecommendation.rating }} 评分</span>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="intro-section tech-card">
          <div class="intro-header">
            <h2 class="intro-title">
              <span class="intro-icon">🏞️</span>
              <span>闽韵云图</span>
            </h2>
          </div>
          <div class="intro-content">
            <p class="intro-text">
              闽韵云图是一个智能化的旅游服务平台，致力于为游客提供全方位的福建旅游服务体验。
              我们整合了AI人工智能技术，为您提供个性化的景点推荐、智能行程规划和24小时在线咨询服务。
            </p>
            <div class="intro-features">
              <div class="feature-item">
                <span class="feature-icon">🎯</span>
                <div class="feature-content">
                  <h4>精准推荐</h4>
                  <p>基于AI算法，为您推荐最适合的景点和路线</p>
                </div>
              </div>
              <div class="feature-item">
                <span class="feature-icon">🤖</span>
                <div class="feature-content">
                  <h4>智能规划</h4>
                  <p>AI助手帮您规划最优行程，节省时间精力</p>
                </div>
              </div>
              <div class="feature-item">
                <span class="feature-icon">💬</span>
                <div class="feature-content">
                  <h4>在线咨询</h4>
                  <p>24小时AI助手随时为您解答旅游疑问</p>
                </div>
              </div>
              <div class="feature-item">
                <span class="feature-icon">🗺️</span>
                <div class="feature-content">
                  <h4>丰富景点</h4>
                  <p>涵盖福建各地热门景点，发现更多精彩</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="quick-actions">
          <div class="action-card tech-card" @click="$router.push('/explore')">
            <div class="action-icon">🗺️</div>
            <h3>景区探索</h3>
            <p>发现福建最美景点</p>
          </div>
          <div class="action-card tech-card" @click="$router.push('/plan')">
            <div class="action-icon">📅</div>
            <h3>行程规划</h3>
            <p>AI智能规划路线</p>
          </div>
          <div class="action-card tech-card" @click="$router.push('/assistant')">
            <div class="action-icon">🤖</div>
            <h3>智能助手</h3>
            <p>24小时在线咨询</p>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Layout from '../components/Layout.vue'
import { useAuthStore } from '../stores/auth'
import { travelService } from '../services/travelService'

const authStore = useAuthStore()

// 实时统计数据
const stats = ref([
  { icon: '🗺️', value: 71, unit: '+', label: '热门景点', key: 'hot_spots' },
  { icon: '👥', value: 100, unit: '+', label: '活跃用户', key: 'active_users' },
  { icon: '📅', value: 0, unit: '+', label: '行程规划', key: 'trip_plans' },
  { icon: '💬', value: 0, unit: '+', label: 'AI咨询', key: 'ai_consultations' }
])

// 热门推荐
const currentRecommendation = ref(0)
const hotRecommendations = ref([])

// 今日推荐
const todayDate = computed(() => {
  const date = new Date()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  const weekday = weekdays[date.getDay()]
  return `${month}月${day}日 星期${weekday}`
})

const todayRecommendation = ref({})

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const data = await travelService.getStatistics()
    if (data) {
      stats.value.forEach(stat => {
        if (data[stat.key] !== undefined) {
          stat.value = data[stat.key]
        }
      })
    }
  } catch (error) {
    console.error('Failed to fetch statistics', error)
  }
}

const fetchRecommendations = async () => {
  try {
    const data = await travelService.getRecommendations()
    if (data) {
      hotRecommendations.value = data.hot || []
      todayRecommendation.value = data.today || {}
    }
  } catch (error) {
    console.error('Failed to fetch recommendations', error)
  }
}

// 自动轮播与数据加载
onMounted(() => {
  fetchRecommendations()
  fetchStatistics()
  
  setInterval(() => {
    if (hotRecommendations.value.length > 0) {
      currentRecommendation.value = (currentRecommendation.value + 1) % hotRecommendations.value.length
    }
  }, 5000)
})
</script>

<style scoped>
.home-page {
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
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 2;
}

.welcome-section {
  text-align: center;
  padding: 4rem 0 3rem;
}

.welcome-title {
  font-size: 3.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 1rem;
  display: inline-flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  font-size: 4rem;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.welcome-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1.5rem;
  font-weight: 300;
}

.intro-section {
  margin: 4rem 0;
  padding: 3rem;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(102, 126, 234, 0.3);
  animation: fadeInUp 0.6s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.intro-header {
  text-align: center;
  margin-bottom: 2rem;
}

.intro-title {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: inline-flex;
  align-items: center;
  gap: 1rem;
  margin: 0;
}

.intro-icon {
  font-size: 3rem;
  filter: drop-shadow(0 0 15px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
}

.intro-content {
  max-width: 1000px;
  margin: 0 auto;
}

.intro-text {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1.1rem;
  line-height: 1.8;
  text-align: center;
  margin-bottom: 3rem;
  padding: 0 1rem;
}

.intro-features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 2rem;
  margin-top: 2rem;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.5rem;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.2);
  transition: all 0.3s ease;
}

.feature-item:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.4);
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.feature-icon {
  font-size: 2.5rem;
  flex-shrink: 0;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.6));
}

.feature-content {
  flex: 1;
}

.feature-content h4 {
  color: #fff;
  font-size: 1.2rem;
  font-weight: 600;
  margin: 0 0 0.5rem 0;
}

.feature-content p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 统计数据区域 */
.stats-section {
  margin: 3rem 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.stat-card {
  padding: 2rem 1.5rem;
  text-align: center;
  position: relative;
  overflow: hidden;
  transition: all 0.4s ease;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 40px rgba(102, 126, 234, 0.4);
}

.stat-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  filter: drop-shadow(0 0 15px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
}

.stat-content {
  position: relative;
  z-index: 1;
}

.stat-value {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.stat-number {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-unit {
  font-size: 1.2rem;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 600;
}

.stat-label {
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.95rem;
}

.stat-glow {
  position: absolute;
  top: -50%;
  right: -20px;
  width: 100px;
  height: 100px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s;
}

.stat-card:hover .stat-glow {
  opacity: 1;
  animation: statPulse 2s ease-in-out infinite;
}

@keyframes statPulse {
  0%, 100% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.3); opacity: 0.8; }
}

/* 热门推荐轮播 */
.hot-recommendations {
  margin: 3rem 0;
  padding: 2.5rem;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-title {
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
}

.section-icon {
  font-size: 2rem;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
}

.carousel-indicators {
  display: flex;
  gap: 0.5rem;
}

.indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.3);
  cursor: pointer;
  transition: all 0.3s;
}

.indicator.active {
  background: rgba(102, 126, 234, 0.8);
  width: 30px;
  border-radius: 5px;
}

.carousel-container {
  overflow: hidden;
  border-radius: 16px;
}

.carousel-track {
  display: flex;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.carousel-item {
  min-width: 100%;
  flex-shrink: 0;
}

.recommendation-card {
  display: flex;
  gap: 2rem;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 16px;
  padding: 2rem;
  border: 1px solid rgba(102, 126, 234, 0.2);
  transition: all 0.3s;
}

.recommendation-card:hover {
  background: rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.4);
  transform: translateX(5px);
}

.recommendation-image {
  width: 150px;
  height: 150px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  flex-shrink: 0;
}

.bg-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.recommendation-card:hover .bg-image {
  transform: scale(1.1);
}

.image-placeholder {
  font-size: 4rem;
  z-index: 1;
  filter: drop-shadow(0 0 15px rgba(102, 126, 234, 0.8));
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
}

.recommendation-content {
  flex: 1;
}

.recommendation-title {
  font-size: 1.8rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 0.75rem;
}

.recommendation-desc {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 1rem;
  font-size: 1rem;
}

.recommendation-tags {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.tag {
  padding: 0.4rem 1rem;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.85rem;
  font-weight: 500;
}

/* 今日推荐 */
.today-recommendation {
  margin: 3rem 0;
  padding: 2.5rem;
}

.recommendation-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.date-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 25px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
}

.date-icon {
  font-size: 1.2rem;
}

.today-content {
  background: rgba(102, 126, 234, 0.1);
  border-radius: 16px;
  padding: 2rem;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.today-card {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.today-image-wrapper {
  width: 200px;
  height: 140px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 8px 25px rgba(0,0,0,0.3);
}

.today-bg-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.today-icon {
  font-size: 5rem;
  filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.8));
  animation: float 3s ease-in-out infinite;
  flex-shrink: 0;
}

.today-info {
  flex: 1;
}

.today-info h3 {
  font-size: 1.8rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 0.75rem;
}

.today-info p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

.today-stats {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.stat-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.6rem 1.2rem;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.9rem;
  font-weight: 500;
}

.badge-icon {
  font-size: 1.1rem;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-top: 4rem;
}

.action-card {
  padding: 3rem 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.4s;
}

.action-card:hover {
  transform: translateY(-10px) scale(1.02);
  box-shadow: 0 20px 60px rgba(102, 126, 234, 0.4);
}

.action-icon {
  font-size: 5rem;
  margin-bottom: 1.5rem;
  filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.8));
  transition: transform 0.4s;
}

.action-card:hover .action-icon {
  transform: scale(1.1) rotate(5deg);
}

.action-card h3 {
  font-size: 1.8rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 0.8rem;
}

.action-card p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 1rem;
  line-height: 1.6;
}

@media (max-width: 1024px) {
  .container {
    padding: 0 1.5rem;
  }
  .welcome-title {
    font-size: 2.5rem;
  }
  .intro-features {
    grid-template-columns: repeat(2, 1fr);
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .recommendation-card {
    flex-direction: column;
    text-align: center;
  }
  .recommendation-image {
    width: 100%;
    height: 200px;
  }
}

@media (max-width: 768px) {
  .home-page {
    padding: 2rem 0;
  }
  .container {
    padding: 0 1rem;
  }
  .welcome-section {
    padding: 2rem 0 1.5rem;
  }
  .welcome-title {
    font-size: 2rem;
    flex-direction: column;
  }
  .welcome-subtitle {
    font-size: 1.2rem;
  }
  .stats-section {
    margin: 2rem 0;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }
  .stat-card {
    padding: 1.5rem 1rem;
  }
  .stat-icon {
    font-size: 2.5rem;
  }
  .stat-number {
    font-size: 2rem;
  }
  .hot-recommendations,
  .today-recommendation {
    padding: 1.5rem;
    margin: 2rem 0;
  }
  .section-title {
    font-size: 1.5rem;
  }
  .section-icon {
    font-size: 1.5rem;
  }
  .recommendation-card {
    flex-direction: column;
    padding: 1.5rem;
  }
  .recommendation-image {
    width: 100%;
    height: 180px;
  }
  .recommendation-title {
    font-size: 1.5rem;
  }
  .recommendation-desc {
    font-size: 0.9rem;
  }
  .recommendation-header {
    flex-direction: column;
    align-items: flex-start;
  }
  .today-card {
    flex-direction: column;
    text-align: center;
  }
  .today-icon {
    font-size: 4rem;
  }
  .today-info h3 {
    font-size: 1.5rem;
  }
  .intro-section {
    padding: 1.5rem 1rem;
    margin: 2rem 0;
  }
  .intro-title {
    font-size: 1.8rem;
  }
  .intro-icon {
    font-size: 2.5rem;
  }
  .intro-text {
    font-size: 0.95rem;
    padding: 0;
    margin-bottom: 2rem;
  }
  .intro-features {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  .feature-item {
    padding: 1rem;
  }
  .feature-icon {
    font-size: 2rem;
  }
  .quick-actions {
    grid-template-columns: 1fr;
    gap: 1.5rem;
    margin-top: 2rem;
  }
  .action-card {
    padding: 2rem 1.5rem;
  }
}

@media (max-width: 480px) {
  .welcome-title {
    font-size: 1.5rem;
  }
  .title-icon {
    font-size: 2rem;
  }
  .stats-grid {
    grid-template-columns: 1fr;
  }
  .stat-number {
    font-size: 1.8rem;
  }
  .section-title {
    font-size: 1.3rem;
  }
  .recommendation-card {
    padding: 1rem;
  }
  .recommendation-image {
    height: 150px;
  }
  .image-placeholder {
    font-size: 3rem;
  }
  .today-recommendation {
    padding: 1rem;
  }
  .today-content {
    padding: 1.5rem;
  }
  .today-icon {
    font-size: 3rem;
  }
  .intro-title {
    font-size: 1.5rem;
  }
  .action-icon {
    font-size: 3.5rem;
  }
}
</style>
