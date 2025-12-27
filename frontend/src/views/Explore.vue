<template>
  <Layout>
    <div class="explore-page">
      <div class="tech-background"></div>
      <div class="animated-particles"></div>
      <div class="container">
        <div class="page-header">
          <h1 class="page-title">
            <span class="title-icon">🗺️</span>
            <span class="title-text">景区探索</span>
            <span class="title-glow"></span>
          </h1>
          <p class="page-subtitle">发现福建最美景点</p>
        </div>

        <div class="search-section">
          <div class="search-box tech-card">
            <el-input
              v-model="searchQuery"
              placeholder="搜索景点名称..."
              size="large"
              class="tech-input"
              @input="handleSearch"
            >
              <template #prefix>
                <span class="search-icon">🔍</span>
              </template>
            </el-input>
          </div>
        </div>

        <div v-if="loading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="attractions.length > 0" class="attractions-grid">
          <div
            v-for="attraction in attractions"
            :key="attraction.id"
            class="attraction-card tech-card"
            @click="showDetail(attraction)"
          >
            <div class="card-image-wrapper">
              <img
                :src="attraction.image || 'https://via.placeholder.com/400x250'"
                :alt="attraction.name"
                class="card-image"
              />
              <div class="card-overlay"></div>
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ attraction.name }}</h3>
              <p class="card-location">📍 {{ attraction.location }}</p>
              <p class="card-description">{{ attraction.description }}</p>
              <div class="card-tags">
                <span class="tag-item">热门</span>
                <div class="card-rating" v-if="attraction.averageRating">
                  <span class="rating-star">⭐</span>
                  <span class="rating-score">{{ attraction.averageRating.toFixed(1) }}</span>
                </div>
              </div>
            </div>
            <div class="card-hover-effect"></div>
          </div>
        </div>

        <div v-else class="empty-state">
          <div class="empty-icon">🔍</div>
          <p class="empty-text">暂无景区数据</p>
        </div>

        <!-- 自定义弹窗 - 无遮罩层 -->
        <Transition name="popup-fade">
          <div v-if="detailVisible" class="custom-popup" @click.self="detailVisible = false">
            <div class="custom-popup-content">
              <!-- 弹窗头部 -->
              <div class="popup-header">
                <h2 class="popup-title">{{ selectedAttraction?.name }}</h2>
                <button class="popup-close-btn" @click="detailVisible = false">✕</button>
              </div>
              
              <!-- 弹窗主体 -->
              <div v-if="selectedAttraction" class="popup-body">
            <!-- 顶部装饰线 -->
            <div class="dialog-top-line"></div>
            
            <!-- 图片区域 -->
            <div class="detail-image-wrapper">
              <div class="image-glow-effect"></div>
              <div class="image-border-glow"></div>
              <img
                :src="selectedAttraction.image || 'https://via.placeholder.com/600x300'"
                :alt="selectedAttraction.name"
                class="detail-image"
              />
              <div class="image-gradient-overlay"></div>
              <div class="image-corner-decoration corner-tl"></div>
              <div class="image-corner-decoration corner-tr"></div>
              <div class="image-corner-decoration corner-bl"></div>
              <div class="image-corner-decoration corner-br"></div>
            </div>

            <!-- 信息卡片区域 -->
            <div class="detail-info-grid">
              <!-- 地理位置 (全宽，紧跟在图片下方) -->
              <div class="info-card info-card-full">
                <div class="card-header">
                  <div class="card-icon-wrapper">
                    <span class="card-icon">🗺️</span>
                    <div class="icon-pulse"></div>
                  </div>
                  <div class="card-title">地理位置</div>
                </div>
                <div class="card-content">
                  <div id="detailMapContainer" class="detail-map-container"></div>
                </div>
                <div class="card-glow"></div>
                <div class="card-line"></div>
              </div>

              <!-- 位置信息 -->
              <div class="info-card">
                <div class="card-header">
                  <div class="card-icon-wrapper">
                    <span class="card-icon">📍</span>
                    <div class="icon-pulse"></div>
                  </div>
                  <div class="card-title">位置信息</div>
                </div>
                <div class="card-content">
                  <div class="card-value">{{ selectedAttraction.location }}</div>
                </div>
                <div class="card-glow"></div>
                <div class="card-line"></div>
              </div>

              <!-- 景点描述 -->
              <div class="info-card">
                <div class="card-header">
                  <div class="card-icon-wrapper">
                    <span class="card-icon">📝</span>
                    <div class="icon-pulse"></div>
                  </div>
                  <div class="card-title">景点描述</div>
                </div>
                <div class="card-content">
                  <div class="card-value">{{ selectedAttraction.description }}</div>
                </div>
                <div class="card-glow"></div>
                <div class="card-line"></div>
              </div>

              <div v-if="selectedAttraction.details" class="info-card info-card-full">
                <div class="card-header">
                  <div class="card-icon-wrapper">
                    <span class="card-icon">ℹ️</span>
                    <div class="icon-pulse"></div>
                  </div>
                  <div class="card-title">详细信息</div>
                </div>
                <div class="card-content">
                  <div class="card-value">{{ selectedAttraction.details }}</div>
                </div>
                <div class="card-glow"></div>
                <div class="card-line"></div>
              </div>
            </div>
            
            <!-- 评论区域 -->
            <div class="reviews-section">
              <div class="section-title">
                <span class="section-icon">💬</span>
                用户评价
              </div>
              
              <!-- 提交评论 -->
              <div class="review-form info-card">
                <div class="form-header">发表评论</div>
                <div class="rating-input">
                  <span class="label">评分：</span>
                  <el-rate v-model="newReview.rating" />
                </div>
                <el-input
                  v-model="newReview.comment"
                  type="textarea"
                  :rows="3"
                  placeholder="分享您的游玩体验..."
                  class="tech-textarea"
                />
                <div class="form-footer">
                  <el-button 
                    type="primary" 
                    :loading="submittingReview" 
                    @click="handleSubmitReview"
                    class="submit-btn"
                  >
                    提交评价
                  </el-button>
                </div>
              </div>

              <!-- 评论列表 -->
              <div class="reviews-list">
                <div v-if="reviews.length === 0" class="no-reviews">
                  暂无评论，快来抢沙发吧！
                </div>
                <div v-for="review in reviews" :key="review.id" class="review-item info-card">
                  <div class="review-header">
                    <span class="reviewer-name">{{ review.username || '匿名用户' }}</span>
                    <el-rate :model-value="review.rating" disabled text-color="#ff9900" />
                    <span class="review-date">{{ new Date(review.createdAt).toLocaleDateString() }}</span>
                  </div>
                  <div class="review-content">{{ review.comment }}</div>
                  <div class="card-glow"></div>
                  <div class="card-line"></div>
                </div>
              </div>
            </div>

            <!-- 底部装饰线 -->
            <div class="dialog-bottom-line"></div>
              </div>
            </div>
          </div>
        </Transition>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import Layout from '../components/Layout.vue'
import { travelService } from '../services/travelService'

import { ElMessage } from 'element-plus'

const searchQuery = ref('')
const attractions = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const selectedAttraction = ref(null)

// 评论相关
const reviews = ref([])
const newReview = ref({
  rating: 5,
  comment: ''
})
const submittingReview = ref(false)

// 地图相关
const map = ref(null)
const markerLayer = ref(null)

watch(detailVisible, (val) => {
  if (val) {
    // 锁定 body 滚动，防止滚动穿透
    document.body.style.overflow = 'hidden'
    document.body.style.position = 'fixed'
    document.body.style.width = '100%'
    document.body.style.top = `-${window.scrollY}px`
    
    nextTick(() => {
      initMap()
    })
  } else {
    // 恢复 body 滚动
    const scrollY = document.body.style.top
    document.body.style.overflow = ''
    document.body.style.position = ''
    document.body.style.width = ''
    document.body.style.top = ''
    window.scrollTo(0, parseInt(scrollY || '0') * -1)
    
    // 弹窗关闭时，销毁地图实例并清空引用
    if (map.value) {
      map.value.destroy()
      map.value = null
      markerLayer.value = null
    }
  }
})

const initMap = () => {
  if (typeof TMap === 'undefined') {
    console.warn('腾讯地图脚本未加载')
    return
  }
  if (!selectedAttraction.value || selectedAttraction.value.latitude === undefined) {
    console.warn('景点数据中缺少坐标信息')
    return
  }
  
  const center = new TMap.LatLng(selectedAttraction.value.latitude, selectedAttraction.value.longitude)
  
  // 每次打开弹窗都初始化一个新的地图实例
  map.value = new TMap.Map('detailMapContainer', {
    center: center,
    zoom: 16,
    viewMode: '3D'
  })
  
  markerLayer.value = new TMap.MultiMarker({
    map: map.value,
    geometries: [
      {
        id: "main",
        position: center,
        properties: {
          title: selectedAttraction.value.name
        }
      }
    ]
  })
}

const loadAttractions = async () => {
  loading.value = true
  try {
    const data = await travelService.getAttractions({ 
      keyword: searchQuery.value 
    })
    // 获取每个景点的评分信息
    if (data && data.length > 0) {
      const promises = data.map(async (attr) => {
        try {
          const reviewsData = await travelService.getReviews(attr.id)
          return { ...attr, averageRating: reviewsData.averageRating || 0 }
        } catch (e) {
          return { ...attr, averageRating: 0 }
        }
      })
      attractions.value = await Promise.all(promises)
    } else {
      attractions.value = []
    }
  } catch (error) {
    console.error('加载景区失败:', error)
    attractions.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadAttractions()
}

const loadReviews = async (attractionId) => {
  try {
    const data = await travelService.getReviews(attractionId)
    reviews.value = data.reviews || []
    if (selectedAttraction.value) {
      selectedAttraction.value.averageRating = data.averageRating || 0
    }
  } catch (error) {
    console.error('加载评论失败:', error)
    reviews.value = []
  }
}

const handleSubmitReview = async () => {
  if (!newReview.value.comment.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  submittingReview.value = true
  try {
    await travelService.addReview({
      attractionId: selectedAttraction.value.id,
      rating: newReview.value.rating,
      comment: newReview.value.comment
    })
    ElMessage.success('评论发表成功')
    newReview.value.comment = ''
    newReview.value.rating = 5
    await loadReviews(selectedAttraction.value.id)
    // 刷新列表以更新外部评分显示
    loadAttractions()
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '发表评论失败，请先登录')
  } finally {
    submittingReview.value = false
  }
}

const showDetail = async (attraction) => {
  try {
    const detail = await travelService.getAttractionDetail(attraction.id)
    selectedAttraction.value = detail || attraction
    await loadReviews(attraction.id)
    detailVisible.value = true
  } catch (error) {
    console.error('加载详情失败:', error)
    selectedAttraction.value = attraction
    detailVisible.value = true
  }
}

onMounted(() => {
  loadAttractions()
})
</script>

<style scoped>
.explore-page {
  min-height: calc(100vh - 80px);
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 3rem 0;
  overflow-x: hidden;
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
  animation: backgroundShift 15s ease infinite;
}

@keyframes backgroundShift {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.8; }
}

/* 增强的粒子系统 */
.animated-particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
  overflow: hidden;
  background-image: 
    /* 大粒子 */
    radial-gradient(3px 3px at 15% 25%, rgba(102, 126, 234, 0.9), transparent),
    radial-gradient(3px 3px at 65% 75%, rgba(118, 75, 162, 0.9), transparent),
    radial-gradient(2px 2px at 85% 15%, rgba(79, 172, 254, 0.9), transparent),
    radial-gradient(3px 3px at 25% 85%, rgba(240, 147, 251, 0.8), transparent),
    /* 中粒子 */
    radial-gradient(2px 2px at 45% 35%, rgba(102, 126, 234, 0.8), transparent),
    radial-gradient(2px 2px at 75% 55%, rgba(118, 75, 162, 0.8), transparent),
    radial-gradient(2px 2px at 35% 65%, rgba(79, 172, 254, 0.8), transparent),
    radial-gradient(2px 2px at 55% 25%, rgba(240, 147, 251, 0.7), transparent),
    /* 小粒子 */
    radial-gradient(1px 1px at 20% 50%, rgba(102, 126, 234, 0.7), transparent),
    radial-gradient(1px 1px at 80% 30%, rgba(118, 75, 162, 0.7), transparent),
    radial-gradient(1px 1px at 50% 80%, rgba(79, 172, 254, 0.7), transparent),
    radial-gradient(1px 1px at 30% 20%, rgba(240, 147, 251, 0.6), transparent),
    radial-gradient(1px 1px at 70% 70%, rgba(102, 126, 234, 0.6), transparent),
    radial-gradient(1px 1px at 10% 60%, rgba(118, 75, 162, 0.6), transparent),
    radial-gradient(1px 1px at 90% 40%, rgba(79, 172, 254, 0.6), transparent),
    radial-gradient(1px 1px at 40% 90%, rgba(240, 147, 251, 0.5), transparent),
    /* 微粒子 */
    radial-gradient(0.5px 0.5px at 12% 18%, rgba(102, 126, 234, 0.5), transparent),
    radial-gradient(0.5px 0.5px at 88% 22%, rgba(118, 75, 162, 0.5), transparent),
    radial-gradient(0.5px 0.5px at 22% 78%, rgba(79, 172, 254, 0.5), transparent),
    radial-gradient(0.5px 0.5px at 78% 82%, rgba(240, 147, 251, 0.4), transparent);
  background-size: 200% 200%;
  animation: particleMove 30s ease infinite, particleTwinkle 4s ease-in-out infinite;
}

@keyframes particleMove {
  0%, 100% {
    background-position: 0% 0%, 100% 100%, 50% 50%, 80% 10%, 90% 40%, 33% 60%, 55% 80%, 15% 80%, 75% 20%, 20% 50%, 80% 30%, 50% 80%, 30% 20%, 70% 70%, 10% 60%, 90% 40%, 40% 90%, 12% 18%, 88% 22%, 22% 78%, 78% 82%;
  }
  25% {
    background-position: 100% 0%, 0% 100%, 30% 70%, 20% 30%, 10% 60%, 66% 40%, 45% 20%, 85% 30%, 25% 80%, 60% 30%, 20% 70%, 70% 20%, 50% 50%, 30% 80%, 20% 40%, 60% 10%, 50% 70%, 32% 28%, 68% 42%, 42% 68%, 58% 72%;
  }
  50% {
    background-position: 100% 100%, 0% 0%, 70% 30%, 60% 50%, 50% 20%, 33% 80%, 75% 60%, 35% 20%, 55% 70%, 80% 50%, 40% 60%, 30% 90%, 70% 30%, 50% 20%, 80% 60%, 20% 80%, 40% 50%, 52% 38%, 48% 62%, 62% 48%, 38% 52%;
  }
  75% {
    background-position: 0% 100%, 100% 0%, 20% 50%, 40% 70%, 30% 80%, 80% 20%, 25% 40%, 65% 60%, 45% 30%, 40% 70%, 60% 50%, 20% 40%, 50% 60%, 70% 30%, 40% 50%, 60% 70%, 30% 40%, 72% 18%, 28% 82%, 82% 28%, 18% 72%;
  }
}

@keyframes particleTwinkle {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

/* 额外的动态发光粒子 */
.animated-particles::before,
.animated-particles::after {
  content: '';
  position: absolute;
  width: 6px;
  height: 6px;
  background: radial-gradient(circle, rgba(102, 126, 234, 1), transparent);
  border-radius: 50%;
  box-shadow: 
    0 0 15px rgba(102, 126, 234, 1),
    0 0 30px rgba(102, 126, 234, 0.8),
    0 0 45px rgba(102, 126, 234, 0.6);
  animation: particleFloat 20s linear infinite;
}

.animated-particles::before {
  left: 15%;
  top: 25%;
  animation-delay: 0s;
  animation-duration: 16s;
}

.animated-particles::after {
  left: 85%;
  top: 65%;
  animation-delay: 6s;
  animation-duration: 19s;
  background: radial-gradient(circle, rgba(118, 75, 162, 1), transparent);
  box-shadow: 
    0 0 15px rgba(118, 75, 162, 1),
    0 0 30px rgba(118, 75, 162, 0.8),
    0 0 45px rgba(118, 75, 162, 0.6);
}

@keyframes particleFloat {
  0% {
    transform: translateY(100vh) translateX(0) scale(0) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) translateX(150px) scale(1.5) rotate(360deg);
    opacity: 0;
  }
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 2;
}

.page-header {
  display: flex;
  flex-direction: column;
  align-items: center;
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
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  animation: titleGlow 3s ease-in-out infinite;
}

@keyframes titleGlow {
  0%, 100% { filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.5)); }
  50% { filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.8)); }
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
  font-weight: 300;
}

.search-section {
  margin-bottom: 3rem;
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 1rem;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.tech-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  border-radius: 12px !important;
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

.search-icon {
  font-size: 1.2rem;
  filter: drop-shadow(0 0 5px rgba(102, 126, 234, 0.8));
}

.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  color: rgba(255, 255, 255, 0.9);
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(102, 126, 234, 0.3);
  border-top-color: rgba(102, 126, 234, 0.8);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 2rem;
}

.attraction-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.attraction-card:hover {
  transform: translateY(-10px) scale(1.02);
  box-shadow: 
    0 20px 60px rgba(102, 126, 234, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 240px;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.attraction-card:hover .card-image {
  transform: scale(1.1);
}

.card-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50%;
  background: linear-gradient(to top, rgba(15, 12, 41, 0.9), transparent);
}

.card-content {
  padding: 1.5rem;
  position: relative;
  z-index: 1;
}

.card-title {
  font-size: 1.3rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 0.5rem;
}

.card-location {
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.9rem;
  margin-bottom: 0.8rem;
}

.card-description {
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.9rem;
  line-height: 1.6;
  margin-bottom: 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.tag-item {
  padding: 0.3rem 0.8rem;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.8rem;
  font-weight: 500;
  transition: all 0.3s;
}

.attraction-card:hover .tag-item {
  background: rgba(102, 126, 234, 0.5);
  border-color: rgba(102, 126, 234, 0.8);
  transform: scale(1.05);
}

.card-hover-effect {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at center, rgba(102, 126, 234, 0.2) 0%, transparent 70%);
  opacity: 0;
  transition: opacity 0.4s;
  pointer-events: none;
}

.attraction-card:hover .card-hover-effect {
  opacity: 1;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  margin-top: 2rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.5));
}

.empty-text {
  color: rgba(255, 255, 255, 0.8);
  font-size: 1.2rem;
}

/* 自定义弹窗样式 - 无遮罩层 */
.custom-popup {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  padding: 100px 20px 40px 20px;
  box-sizing: border-box;
  pointer-events: none;
}

.custom-popup-content {
  width: 70%;
  max-width: 1200px;
  max-height: calc(100vh - 140px);
  background-color: #0d1b2a;
  background-image: 
    linear-gradient(rgba(0, 200, 200, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 200, 200, 0.06) 1px, transparent 1px),
    radial-gradient(circle at 20% 30%, rgba(0, 180, 216, 0.2) 0%, transparent 50%),
    radial-gradient(circle at 80% 70%, rgba(0, 119, 182, 0.2) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(72, 202, 228, 0.12) 0%, transparent 70%),
    linear-gradient(135deg, rgba(13, 27, 42, 0.98) 0%, rgba(27, 38, 59, 0.98) 50%, rgba(15, 32, 50, 0.98) 100%);
  background-size: 50px 50px, 50px 50px, 100% 100%, 100% 100%, 100% 100%, 100% 100%;
  border: 3px solid rgba(0, 180, 216, 0.6);
  border-radius: 24px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-shadow: 
    0 0 80px rgba(0, 180, 216, 0.4),
    0 0 40px rgba(72, 202, 228, 0.3),
    0 25px 80px rgba(0, 0, 0, 0.7),
    0 0 0 1px rgba(255, 255, 255, 0.1),
    inset 0 2px 0 rgba(255, 255, 255, 0.1);
  pointer-events: auto;
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem 2rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-bottom: 2px solid rgba(102, 126, 234, 0.3);
  flex-shrink: 0;
}

.popup-title {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.popup-close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  cursor: pointer;
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.popup-close-btn:hover {
  background: rgba(255, 100, 100, 0.3);
  color: #fff;
  transform: rotate(90deg);
}

.popup-body {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 2rem;
  padding-bottom: 3rem;
  color: rgba(255, 255, 255, 0.9);
}

/* 弹窗动画 */
.popup-fade-enter-active,
.popup-fade-leave-active {
  transition: opacity 0.3s ease;
}

.popup-fade-enter-active .custom-popup-content,
.popup-fade-leave-active .custom-popup-content {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.popup-fade-enter-from,
.popup-fade-leave-to {
  opacity: 0;
}

.popup-fade-enter-from .custom-popup-content,
.popup-fade-leave-to .custom-popup-content {
  transform: scale(0.9) translateY(-20px);
  opacity: 0;
}

.tech-dialog :deep(.el-dialog__body.el-dialog__body) {
  background-color: transparent !important;
}

@keyframes backgroundMove {
  0%, 100% {
    background-position: 
      0 0,
      0 0,
      0% 0%,
      100% 100%,
      50% 50%,
      0% 0%;
  }
  50% {
    background-position: 
      50px 50px,
      50px 50px,
      100% 100%,
      0% 0%,
      30% 70%,
      100% 100%;
  }
}

.tech-dialog :deep(.el-dialog)::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 24px;
  padding: 2px;
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.5) 0%, 
    rgba(118, 75, 162, 0.5) 50%,
    rgba(79, 172, 254, 0.5) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  animation: borderGlow 3s ease-in-out infinite;
  pointer-events: none;
  z-index: -1;
}

@keyframes borderGlow {
  0%, 100% {
    opacity: 0.5;
    filter: blur(0px);
  }
  50% {
    opacity: 1;
    filter: blur(2px);
  }
}

.tech-dialog :deep(.el-dialog)::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: 
    radial-gradient(circle at 30% 30%, rgba(102, 126, 234, 0.2) 0%, transparent 40%),
    radial-gradient(circle at 70% 70%, rgba(118, 75, 162, 0.2) 0%, transparent 40%),
    radial-gradient(circle at 50% 50%, rgba(79, 172, 254, 0.15) 0%, transparent 50%);
  animation: rotateGlow 15s linear infinite;
  pointer-events: none;
  z-index: 0;
}

@keyframes rotateGlow {
  0% {
    transform: rotate(0deg) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: rotate(180deg) scale(1.2);
    opacity: 0.8;
  }
  100% {
    transform: rotate(360deg) scale(1);
    opacity: 0.6;
  }
}

.tech-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.1) 0%, 
    rgba(118, 75, 162, 0.1) 100%) !important;
  background-color: transparent !important;
  border-bottom: 2px solid;
  border-image: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.5), 
    rgba(118, 75, 162, 0.5), 
    transparent) 1;
  padding: 1.5rem;
  position: relative;
  z-index: 1;
}

.tech-dialog :deep(.el-dialog__header)::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(255, 255, 255, 0.1), 
    transparent);
  animation: headerShimmer 3s ease-in-out infinite;
}

@keyframes headerShimmer {
  0%, 100% {
    left: -100%;
  }
  50% {
    left: 100%;
  }
}

.tech-dialog :deep(.el-dialog__title) {
  color: #fff !important;
  font-size: 1.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 50%, #4facfe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.5));
  animation: titlePulse 3s ease-in-out infinite;
}

@keyframes titlePulse {
  0%, 100% {
    filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.5));
  }
  50% {
    filter: drop-shadow(0 0 20px rgba(102, 126, 234, 0.8));
  }
}

.tech-dialog :deep(.el-dialog__body) {
  padding: 0 !important;
  background: transparent !important;
  background-color: transparent !important;
  color: rgba(255, 255, 255, 0.9) !important;
  position: relative;
  z-index: 1;
  flex: 1;
  min-height: 0;
  overflow-y: auto !important;
  overflow-x: hidden !important;
  -webkit-overflow-scrolling: touch;
  overscroll-behavior: contain;
  touch-action: pan-y;
}

.detail-content {
  color: rgba(255, 255, 255, 0.9) !important;
  position: relative;
  z-index: 1;
  padding: 2rem;
  padding-bottom: 3rem;
}

/* 顶部装饰线 */
.dialog-top-line {
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.8), 
    rgba(118, 75, 162, 0.8), 
    rgba(79, 172, 254, 0.8), 
    transparent);
  margin-bottom: 2rem;
  position: relative;
  animation: lineGlow 3s ease-in-out infinite;
}

.dialog-top-line::before {
  content: '';
  position: absolute;
  top: -1px;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.4), 
    transparent);
  animation: lineShimmer 2s ease-in-out infinite;
}

@keyframes lineGlow {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

@keyframes lineShimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* 底部装饰线 */
.dialog-bottom-line {
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(79, 172, 254, 0.8), 
    rgba(118, 75, 162, 0.8), 
    rgba(102, 126, 234, 0.8), 
    transparent);
  margin-top: 2rem;
  position: relative;
  animation: lineGlow 3s ease-in-out infinite;
}

.detail-image-wrapper {
  margin-bottom: 2rem;
  height: 600px;
  border-radius: 20px;
  overflow: hidden;
  position: relative;
  box-shadow: 
    0 15px 40px rgba(0, 0, 0, 0.6),
    0 0 60px rgba(102, 126, 234, 0.4),
    inset 0 0 30px rgba(102, 126, 234, 0.1);
  border: 2px solid rgba(102, 126, 234, 0.4);
  background: rgba(15, 12, 41, 0.5);
}

.image-glow-effect {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.5) 0%, transparent 70%);
  animation: imageGlowRotate 8s linear infinite;
  pointer-events: none;
  z-index: 1;
}

@keyframes imageGlowRotate {
  0% {
    transform: rotate(0deg) scale(1);
    opacity: 0.4;
  }
  50% {
    transform: rotate(180deg) scale(1.3);
    opacity: 0.7;
  }
  100% {
    transform: rotate(360deg) scale(1);
    opacity: 0.4;
  }
}

.image-border-glow {
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border-radius: 20px;
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.6), 
    rgba(118, 75, 162, 0.6), 
    rgba(79, 172, 254, 0.6));
  z-index: 0;
  opacity: 0;
  animation: borderPulse 3s ease-in-out infinite;
  filter: blur(8px);
}

@keyframes borderPulse {
  0%, 100% {
    opacity: 0.3;
  }
  50% {
    opacity: 0.7;
  }
}

.detail-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  position: relative;
  z-index: 2;
  transition: transform 0.5s ease;
  border-radius: 18px;
}

.detail-image-wrapper:hover .detail-image {
  transform: scale(1.02);
}

.image-gradient-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50%;
  background: linear-gradient(to top, 
    rgba(15, 12, 41, 0.9) 0%, 
    rgba(15, 12, 41, 0.5) 50%,
    transparent 100%);
  pointer-events: none;
  z-index: 3;
}

/* 图片四角装饰 */
.image-corner-decoration {
  position: absolute;
  width: 30px;
  height: 30px;
  z-index: 4;
  pointer-events: none;
}

.corner-tl {
  top: 10px;
  left: 10px;
  border-top: 2px solid rgba(102, 126, 234, 0.8);
  border-left: 2px solid rgba(102, 126, 234, 0.8);
  border-top-left-radius: 8px;
}

.corner-tr {
  top: 10px;
  right: 10px;
  border-top: 2px solid rgba(118, 75, 162, 0.8);
  border-right: 2px solid rgba(118, 75, 162, 0.8);
  border-top-right-radius: 8px;
}

.corner-bl {
  bottom: 10px;
  left: 10px;
  border-bottom: 2px solid rgba(79, 172, 254, 0.8);
  border-left: 2px solid rgba(79, 172, 254, 0.8);
  border-bottom-left-radius: 8px;
}

.corner-br {
  bottom: 10px;
  right: 10px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.8);
  border-right: 2px solid rgba(102, 126, 234, 0.8);
  border-bottom-right-radius: 8px;
}

/* 信息卡片网格布局 */
.detail-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.info-card {
  background: 
    linear-gradient(135deg, rgba(15, 12, 41, 0.8) 0%, rgba(30, 27, 75, 0.8) 100%);
  backdrop-filter: blur(15px);
  border-radius: 16px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  padding: 1.5rem;
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 
    0 8px 25px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.info-card-full {
  grid-column: 1 / -1;
}

.info-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.2), 
    transparent);
  transition: left 0.6s;
}

.info-card:hover::before {
  left: 100%;
}

.info-card:hover {
  border-color: rgba(102, 126, 234, 0.6);
  transform: translateY(-5px);
  box-shadow: 
    0 15px 40px rgba(102, 126, 234, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
  position: relative;
  z-index: 1;
}

.card-icon-wrapper {
  position: relative;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.4);
}

.card-icon {
  font-size: 1.8rem;
  filter: drop-shadow(0 0 10px rgba(102, 126, 234, 0.8));
  position: relative;
  z-index: 2;
  animation: iconFloat 3s ease-in-out infinite;
}

@keyframes iconFloat {
  0%, 100% {
    transform: translateY(0px) scale(1);
  }
  50% {
    transform: translateY(-5px) scale(1.1);
  }
}

.icon-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  height: 100%;
  border-radius: 12px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.4) 0%, transparent 70%);
  animation: pulseGlow 2s ease-in-out infinite;
  z-index: 1;
}

@keyframes pulseGlow {
  0%, 100% {
    opacity: 0.5;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  position: relative;
  z-index: 1;
}

.card-content {
  position: relative;
  z-index: 1;
}

.card-value {
  color: rgba(255, 255, 255, 0.9) !important;
  line-height: 1.7;
  font-size: 0.95rem;
}

.card-glow {
  position: absolute;
  top: -50%;
  right: -20px;
  width: 100px;
  height: 100px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.info-card:hover .card-glow {
  opacity: 1;
  animation: cardGlowPulse 2s ease-in-out infinite;
}

@keyframes cardGlowPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.3);
    opacity: 0.8;
  }
}

.card-line {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, 
    rgba(102, 126, 234, 0.8), 
    rgba(118, 75, 162, 0.8));
  transition: width 0.5s ease;
}

.info-card:hover .card-line {
  width: 100%;
}

.detail-map-container {
  width: 100%;
  height: 350px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(102, 126, 234, 0.4);
  background: rgba(15, 12, 41, 0.5);
}

/* 关闭按钮 */
.dialog-footer {
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: flex-end;
  background: rgba(15, 12, 41, 0.3) !important;
  background-color: rgba(15, 12, 41, 0.3) !important;
  border-top: 1px solid rgba(102, 126, 234, 0.2);
}

.tech-close-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.5rem;
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.2) 0%, 
    rgba(118, 75, 162, 0.2) 100%);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.tech-close-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(255, 255, 255, 0.1), 
    transparent);
  transition: left 0.5s;
}

.tech-close-btn:hover::before {
  left: 100%;
}

.tech-close-btn:hover {
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.4) 0%, 
    rgba(118, 75, 162, 0.4) 100%);
  border-color: rgba(102, 126, 234, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.close-icon {
  font-size: 1.2rem;
  font-weight: 700;
}

.close-text {
  position: relative;
  z-index: 1;
}

@media (max-width: 1024px) {
  .container {
    padding: 0 1.5rem;
  }
  .attractions-grid {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 1.5rem;
  }
}

@media (max-width: 768px) {
  .explore-page {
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
  .search-box {
    padding: 0.75rem;
  }
  .attractions-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .attraction-card {
    border-radius: 16px;
  }
  .card-content {
    padding: 1.2rem;
  }
  .card-title {
    font-size: 1.1rem;
  }
  .tech-dialog :deep(.el-dialog) {
    width: 95% !important;
    max-width: 95% !important;
    margin: 2vh auto !important;
    max-height: 90vh !important;
    overflow: hidden !important;
    top: 5vh !important;
  }
  .tech-dialog :deep(.el-dialog__body) {
    max-height: calc(85vh - 60px) !important;
    overflow-y: auto !important;
    -webkit-overflow-scrolling: touch !important;
    padding-bottom: 2rem !important;
  }
  .detail-content {
    padding: 1.5rem;
  }
  .detail-info-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  .info-card {
    padding: 1.2rem;
  }
  .card-icon-wrapper {
    width: 40px;
    height: 40px;
  }
  .card-icon {
    font-size: 1.5rem;
  }
  .card-title {
    font-size: 0.9rem;
  }
  .card-value {
    font-size: 0.85rem;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 1.5rem;
    flex-direction: column;
  }
  .attractions-grid {
    gap: 1rem;
  }
  .card-image-wrapper {
    height: 200px;
  }
  .tech-dialog :deep(.el-dialog) {
    width: 98% !important;
    margin: 1vh auto !important;
    max-height: 88vh !important;
    overflow: hidden !important;
    top: 6vh !important;
  }
  .tech-dialog :deep(.el-dialog__body) {
    max-height: calc(80vh - 50px) !important;
    overflow-y: auto !important;
    -webkit-overflow-scrolling: touch !important;
    padding-bottom: 3rem !important;
  }
  .detail-content {
    padding: 1rem;
  }
  .detail-image-wrapper {
    height: 250px;
    margin-bottom: 1rem;
  }
  .info-card {
    padding: 1rem;
  }
}

/* 评论区样式 */
.reviews-section {
  margin-top: 3rem;
  padding-top: 2rem;
  border-top: 1px solid rgba(102, 126, 234, 0.3);
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #fff;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.review-form {
  margin-bottom: 2rem;
  /* Inherits dark background from .info-card */
}

.form-header {
  font-size: 1.1rem;
  color: #fff;
  margin-bottom: 1rem;
}

.rating-input {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  color: rgba(255, 255, 255, 0.9);
}

.tech-textarea :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  color: #fff !important;
}

.form-footer {
  margin-top: 1rem;
  display: flex;
  justify-content: flex-end;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.review-item {
  /* Styles inherited from .info-card */
}

.review-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.5rem;
  position: relative;
  z-index: 1;
}

.reviewer-name {
  font-weight: 600;
  color: #667eea;
}

.review-date {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.5);
  margin-left: auto;
}

.review-content {
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.5;
  position: relative;
  z-index: 1;
}

.no-reviews {
  text-align: center;
  color: rgba(255, 255, 255, 0.5);
  padding: 2rem;
}

.card-rating {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(0, 0, 0, 0.3);
  padding: 2px 8px;
  border-radius: 12px;
}

.rating-star {
  font-size: 0.8rem;
}

.rating-score {
  color: #ff9900;
  font-weight: bold;
  font-size: 0.9rem;
}
</style>
