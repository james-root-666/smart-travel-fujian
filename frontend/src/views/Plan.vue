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
                    <el-checkbox value="自然风光">自然风光</el-checkbox>
                    <el-checkbox value="历史文化">历史文化</el-checkbox>
                    <el-checkbox value="美食体验">美食体验</el-checkbox>
                    <el-checkbox value="休闲度假">休闲度假</el-checkbox>
                  </el-checkbox-group>
                </el-form-item>
                <el-form-item label="预算(元)">
                  <el-slider
                    v-model="form.priceRange"
                    range
                    :min="0"
                    :max="20000"
                    :step="100"
                    class="tech-slider"
                  />
                  <div class="price-labels">
                    <span>￥{{ form.priceRange[0] }}</span> - <span>￥{{ form.priceRange[1] }}</span>
                  </div>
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
              <div class="section-header">
                <h3 class="card-title">为您推荐的方案</h3>
                <span class="plan-tag">{{ plans.length }} 个方案</span>
              </div>
              <div class="plans-list">
                <div
                  v-for="(plan, index) in plans"
                  :key="index"
                  class="plan-item"
                  :class="{ active: selectedPlanIndex === index }"
                  @click="selectPlan(index)"
                >
                  <div class="plan-badge" v-if="index === 0">✨ 最佳推荐</div>
                  <div class="plan-content-wrapper">
                    <div class="plan-header-row">
                      <span class="plan-icon-circle">{{ index + 1 }}</span>
                      <h4 class="plan-name">行程方案 {{ index + 1 }}</h4>
                    </div>
                    <p class="plan-summary" :title="plan.summary">{{ plan.summary || '点击查看详细行程规划与地图路线...' }}</p>
                    <div class="plan-footer">
                      <span class="plan-meta">预计 {{ form.days }} 天</span>
                      <span class="view-btn">查看详情 <span>→</span></span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="map-section">
            <div class="map-card tech-card">
              <h3 class="card-title">路线地图</h3>
              <div id="planMapContainer" class="map-container">
                <div v-if="selectedPlanIndex === -1" class="map-placeholder">
                  <span class="map-icon">🗺️</span>
                  <p>选择方案查看地图路线</p>
                </div>
              </div>
            </div>

            <!-- 详细计划展示 -->
            <div v-if="selectedPlanIndex !== -1" class="plan-details-section tech-card">
              <h3 class="card-title">详细行程安排</h3>
              <div class="day-groups">
                <div v-for="(day, dIdx) in groupedAttractions" :key="dIdx" class="day-group">
                  <div class="day-header">
                    <span class="day-badge">{{ day.dayLabel }}</span>
                    <span v-if="day.date" class="day-date">{{ day.date }}</span>
                  </div>
                  <div class="attractions-timeline">
                    <div v-for="(attr, aIdx) in day.items" :key="aIdx" class="attraction-detail-card">
                      <div class="attr-main">
                        <div class="attr-info">
                          <div class="attr-time-tag" v-if="attr.time">{{ attr.time }}</div>
                          <h4 class="attr-name">{{ attr.name }}</h4>
                          <div class="attr-content">
                            <p class="attr-display-text" v-if="attr.displayContent">{{ attr.displayContent }}</p>
                            <p class="attr-location" v-if="attr.location">📍 {{ attr.location }}</p>
                            <p class="attr-desc" v-if="attr.description">{{ attr.description }}</p>
                          </div>
                          <div v-if="attr.transportation || attr.notes" class="attr-transport">
                            <span class="transport-icon">ℹ️</span>
                            <span>{{ attr.transportation || attr.notes }}</span>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div v-if="selectedPlan && selectedPlan.notes && selectedPlan.notes.length" class="plan-notes">
                <h4 class="notes-title">💡 温馨提示</h4>
                <ul class="notes-list">
                  <li v-for="(note, nidx) in selectedPlan.notes" :key="nidx">{{ note }}</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, computed, onUnmounted, nextTick } from 'vue'
import Layout from '../components/Layout.vue'
import { travelService } from '../services/travelService'
import { ElMessage } from 'element-plus'

const planning = ref(false)
const plans = ref([])
const selectedPlanIndex = ref(-1)
let map = null
let markerLayer = null
let polylineLayer = null

const form = reactive({
  destination: '',
  startDate: '',
  days: 3,
  preferences: [],
  priceRange: [1000, 5000]
})

const selectedPlan = computed(() => {
  if (selectedPlanIndex.value === -1 || plans.value.length === 0) return null
  return plans.value[selectedPlanIndex.value]
})

const groupedAttractions = computed(() => {
  if (!selectedPlan.value) return []
  
  const plan = selectedPlan.value
  const attractionsList = plan.attractions || []
  
  // 方案 1: 标准 itinerary 结构 (适配 AI 返回的新格式)
  if (plan.itinerary && Array.isArray(plan.itinerary)) {
    return plan.itinerary.map(day => {
      let items = []
      
      // 情况 A: day 对象里直接有 activities/items 详细数组
      const rawItems = day.activities || day.itinerary || day.items || day.plan
      
      if (Array.isArray(rawItems) && rawItems.length > 0) {
        items = rawItems.map(item => {
          const name = item.attraction || item.name || item.activity || ''
          // 尝试从全局 attractions 列表里找详细信息（含坐标）
          const detail = attractionsList.find(a => 
            (a.name && name.includes(a.name)) || (name && a.name && a.name.includes(name))
          )
          return {
            ...detail, // 混入坐标和详细描述
            ...item,   // 覆盖当天的特殊说明
            name: detail ? detail.name : name,
            displayContent: item.description || item.notes || ''
          }
        })
      } 
      // 情况 B: day 对象里只有 locations 字符串数组和 route 描述 (您遇到的情况)
      else if (day.locations && Array.isArray(day.locations)) {
        // 1. 先把 locations 里的地点转为景点卡片
        items = day.locations.map(locName => {
          const detail = attractionsList.find(a => a.name === locName || a.name.includes(locName) || locName.includes(a.name))
          return {
            ...detail,
            name: locName, // 保持原始名称
            displayContent: detail ? detail.description : '', // 显示景点简介
            location: detail ? detail.location : ''
          }
        })
        
        // 2. 如果有 route 字段，把它作为一个特殊的“行程概览”条目加在最前面或展示在 header
        if (day.route) {
          // 这里我们将 route 作为一个特殊的文本 item 加入，或者您也可以修改 template 专门展示 route
          // 为了简单适配现有 template，我们把它加为第一个 item，但标记为 route 类型
          items.unshift({
            name: '🚶 行程路线',
            displayContent: day.route,
            transportation: '当日交通安排'
          })
        }
      }

      return {
        dayLabel: `Day ${day.day}`,
        dayNumber: day.day, 
        date: day.date,
        items
      }
    })
  }

  // 方案 2: 旧版结构 (兼容代码)
  if (plan.attractions && Array.isArray(plan.attractions)) {
     // ... (原有兼容逻辑保持不变或者直接简化，因为 AI 现在倾向于返回 itinerary)
     // 为防止死代码，保留一个简单的 fallback
    const groups = {}
    plan.attractions.forEach(attr => {
      const day = attr.day || 1
      if (!groups[day]) groups[day] = []
      groups[day].push(attr)
    })
     return Object.keys(groups).map(day => ({
      dayLabel: `Day ${day}`,
      dayNumber: day,
      items: groups[day]
    })).sort((a, b) => a.dayNumber - b.dayNumber)
  }

  return []
})

const handlePlan = async () => {
  if (!form.destination || !form.startDate) {
    ElMessage.warning('请填写目的地和出发日期')
    return
  }

  planning.value = true
  selectedPlanIndex.value = -1 
  plans.value = [] // Clear old plans
  
  try {
    const response = await travelService.planTrip({
      destination: form.destination,
      startDate: form.startDate,
      days: form.days,
      preferences: form.preferences,
      priceRange: form.priceRange
    })
    
    if (response && response.plan) {
      let rawData = response.plan.planDetails
        let planData = null
      
      const robustParse = (str) => {
        try {
          // 1. 尝试标准 JSON 解析
          return JSON.parse(str)
        } catch (e) {
          console.warn('Standard JSON parse failed, trying lenient mode...', e)
          try {
            // 2. 尝试更宽容的解析 (new Function)
            // 可以处理尾随逗号、单引号、属性名无引号等 JS 对象格式错误
            // 安全性注意：仅用于解析可信来源（如 AI）的数据
            return new Function('return ' + str)()
          } catch (e2) {
             throw e // 抛出原始错误
          }
        }
      }

      if (typeof rawData === 'string') {
        try {
          // Normalize JSON string
          let cleaned = rawData.replace(/```json\n?|```/g, '').trim()
          cleaned = cleaned.replace(/(\d)圩(\d)/g, '$11$2') // Fix common typo
          
          // 尝试修复常见的未转义换行符问题
          // 如果字符串中有未转义的换行符（但不是在对象结构中），尝试替换
          // 这里做一个简单的清理，移除可能会破坏 JSON 的控制字符
          cleaned = cleaned.replace(/[\u0000-\u0019]+/g, ' ') 
          
          planData = robustParse(cleaned)
        } catch (e) {
          console.error('JSON Parse failed', e)
          // Try aggressive extraction
          const match = rawData.match(/\{[\s\S]*\}/)
          if (match) {
            try {
              let innerClean = match[0].replace(/(\d)圩(\d)/g, '$11$2')
              planData = robustParse(innerClean)
            } catch (innerE) {
              console.error('Aggressive parse failed', innerE)
            }
          }
        }
      } else {
        planData = rawData
      }

      if (planData) {
        // Fix: Ensure notes is an array (AI might return a long string)
        if (planData.notes && typeof planData.notes === 'string') {
          planData.notes = planData.notes.split(/\r?\n/).filter(n => n.trim().length > 0)
        }

        plans.value = [planData]
        ElMessage.success('行程规划成功！')
        
        await nextTick()
        selectPlan(0)
      } else {
        console.error('Plan data parsing failed. Raw data:', rawData)
        throw new Error('行程详情解析失败，请尝试重新生成')
      }
    } else {
      throw new Error('服务器未返回有效的规划方案')
    }
  } catch (error) {
    console.error('Plan error', error)
    ElMessage.error('规划失败：' + (error.message || '请稍后重试'))
  } finally {
    planning.value = false
  }
}

const selectPlan = async (index) => {
  selectedPlanIndex.value = index
  await nextTick()
  initMap()
}

const initMap = () => {
  if (typeof TMap === 'undefined') {
    console.error('TMap utility missing')
    return
  }

  if (map) {
    map.destroy()
    map = null
  }

  const container = document.getElementById('planMapContainer')
  if (!container) return

  // Default center based on destination
  let centerArr = [24.479833, 118.089425] // Xiamen default
  if (form.destination.includes('福州')) centerArr = [26.0745, 119.2965]
  if (form.destination.includes('漳州')) centerArr = [24.5167, 117.6583]
  
  const center = new TMap.LatLng(centerArr[0], centerArr[1])
  
  map = new TMap.Map(container, {
    center: center,
    zoom: 11,
    viewMode: '3D',
    mapStyleId: 'style1'
  })

  renderRouteOnMap()
}

const parseCoord = (val) => {
  if (typeof val === 'number') return val
  if (typeof val === 'string') {
    const cleaned = val.replace(/[^\d.]/g, match => match === '圩' ? '1' : '')
    return parseFloat(cleaned) || 0
  }
  return 0
}

const renderRouteOnMap = async () => {
  if (!selectedPlan.value || !groupedAttractions.value.length) return

  const markers = []
  const allPathSegments = []
  const daysItems = groupedAttractions.value

  const coordMap = {
    // 厦门
    '鼓浪屿': [24.4447, 118.0674],
    '南普陀寺': [24.4410, 118.0897],
    '厦门大学': [24.4354, 118.0963],
    '环岛路': [24.4222, 118.1103],
    '曾厝垵': [24.4294, 118.1235],
    '中山路': [24.4534, 118.0777],
    '集美学村': [24.5639, 118.0997],
    '日光岩': [24.4429, 118.0689],
    '菽庄花园': [24.4394, 118.0699],
    // 福州
    '三坊七巷': [26.0838, 119.2965],
    '鼓山': [26.0617, 119.3892],
    '西湖公园': [26.0924, 119.2893],
    '福州国家森林公园': [26.1511, 119.2941],
    // 漳州
    '漳州古城': [24.5167, 117.6583],
    '田螺坑土楼群': [24.7122, 117.1258],
    '云水谣古镇': [24.6931, 117.1408],
    '南靖土楼': [24.7122, 117.1258],
    '东山岛': [23.7022, 117.4258]
  }

  let baseLat = 24.479833;
  let baseLng = 118.089425;
  if (form.destination.includes('福州')) { baseLat = 26.0745; baseLng = 119.2965; }
  if (form.destination.includes('漳州')) { baseLat = 24.5167; baseLng = 117.6583; }

  // 1. 先收集所有景点的坐标和 Marker
  const allTripPoints = []
  const visitedLocations = new Set() // Track visited locations to prevent duplicate markers
  
  for (let d = 0; d < daysItems.length; d++) {
    const day = daysItems[d]
    
    for (let i = 0; i < day.items.length; i++) {
        const attr = day.items[i]
        const text = attr.displayContent || attr.name || ''
        const isAction = !attr.location && !attr.latitude && 
                        (text.includes('抵达') || text.includes('入住') || text.includes('返程') || text.includes('退房'));
        if (isAction) continue

        let coords;
        let matchedKeyName = null;
        
        const aiLat = parseCoord(attr.latitude)
        const aiLng = parseCoord(attr.longitude)

        if (aiLat !== 0 && aiLng !== 0) {
            coords = [aiLat, aiLng]
        } else {
            // 通过名称匹配坐标库
            // 1. 尝试直接匹配
            if (coordMap[attr.name]) {
                coords = coordMap[attr.name]
            } 
            // 2. 尝试模糊匹配 (Key 包含 Name 或 Name 包含 Key)
            else {
                const matchedKey = Object.keys(coordMap).find(k => attr.name.includes(k) || k.includes(attr.name))
                if (matchedKey) {
                    coords = coordMap[matchedKey]
                    matchedKeyName = matchedKey // 记录匹配到的标准地名
                }
            }
        }
        
        // 如果找不到坐标，跳过该点
        if (!coords) continue
        
        const position = new TMap.LatLng(coords[0], coords[1])
        
        // Add to route path (always, unless it's a super-close consecutive point)
        let isConsecutiveDup = false
        if (allTripPoints.length > 0) {
            const lastPoint = allTripPoints[allTripPoints.length - 1]
            const dist = Math.sqrt(Math.pow(lastPoint.getLat() - coords[0], 2) + Math.pow(lastPoint.getLng() - coords[1], 2))
            if (dist < 0.002) {
                isConsecutiveDup = true
            }
        }
        
        if (!isConsecutiveDup) {
            allTripPoints.push(position)
        }

        // Check for global duplicates for MARKERS (Visual clutter reduction)
        const coordKey = `${coords[0].toFixed(4)},${coords[1].toFixed(4)}`
        if (visitedLocations.has(coordKey)) {
            continue // Skip adding visual marker if location already marked
        }
        visitedLocations.add(coordKey)

        // 使用匹配到的标准地名，或者原始名称
        let finalName = matchedKeyName || attr.name

        markers.push({
            id: `marker-${d}-${i}`,
            styleId: 'marker',
            position: position,
            label: {
                content: `[${markers.length + 1}] ${finalName}`,
                offset: { x: 0, y: -45 },
                style: {
                    color: '#fff',
                    fontSize: '14px',
                    fontWeight: 'bold',
                    backgroundColor: '#3777FF',
                    padding: '6px 14px',
                    borderRadius: '4px',
                    border: '1px solid #fff',
                    boxShadow: '0 4px 8px rgba(0,0,0,0.4)',
                    whiteSpace: 'nowrap'
                }
            }
        })
    }
  }

  // 2. 使用路线规划服务获取真实的道路轨迹（连接所有点）
  if (allTripPoints.length > 1 && typeof TMap.service !== 'undefined') {
      try {
          const driving = new TMap.service.Driving({
              policy: 'LEAST_TIME' 
          });

          // 延迟函数避免并发过高触发 QPS 限制
          const sleep = (ms) => new Promise(resolve => setTimeout(resolve, ms));

          for (let p = 0; p < allTripPoints.length - 1; p++) {
              try {
                if (p > 0) await sleep(300); 

                const res = await driving.search({
                    from: allTripPoints[p],
                    to: allTripPoints[p+1]
                });

                if (res.result && res.result.routes && res.result.routes[0] && res.result.routes[0].polyline) {
                    let poly = res.result.routes[0].polyline;
                    // 鲁棒性检查：如果返回的是经纬度数字平铺数组 [lat, lng, lat, lng...]，转换它
                    if (poly.length > 0 && typeof poly[0] === 'number') {
                        const newPoly = [];
                        for (let n = 0; n < poly.length; n += 2) {
                            newPoly.push(new TMap.LatLng(poly[n], poly[n+1]));
                        }
                        poly = newPoly;
                    }
                    
                    if (poly.length >= 2) {
                        allPathSegments.push(poly);
                    } else {
                        allPathSegments.push([allTripPoints[p], allTripPoints[p+1]]);
                    }
                } else {
                    allPathSegments.push([allTripPoints[p], allTripPoints[p+1]]);
                }
              } catch (searchErr) {
                console.error('Single route segment search failed:', searchErr);
                allPathSegments.push([allTripPoints[p], allTripPoints[p+1]]);
              }
          }
      } catch (e) {
          console.warn('Driving service initialization failed:', e);
          allPathSegments.push(allTripPoints);
      }
  } else if (allTripPoints.length > 1) {
      allPathSegments.push(allTripPoints);
  }


  // 4. 清洗路径数据，确保所有 segment 都是有效的数组且包含至少 2 个点
  const validPathSegments = allPathSegments.filter(path => Array.isArray(path) && path.length >= 2);

  // 3. 渲染 Marker
  if (markers.length > 0) {
    markerLayer = new TMap.MultiMarker({
      id: 'marker-layer',
      map: map,
      styles: {
        'marker': new TMap.MarkerStyle({
          'width': 25,
          'height': 35,
          'anchor': { x: 12, y: 35 },
          'src': 'https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/marker_blue.png'
        })
      },
      geometries: markers
    })
  }

  // 4. 渲染多段路线 (MultiPolyline)
  if (validPathSegments.length > 0) {
    const geometries = validPathSegments.map((path, idx) => ({
        id: 'pl-' + idx,
        styleId: 'style_blue',
        paths: path
    }));

    polylineLayer = new TMap.MultiPolyline({
      id: 'polyline-layer',
      map: map,
      styles: {
        'style_blue': new TMap.PolylineStyle({
          'color': '#3777FF',
          'width': 8,
          'showArrow': true,
          'arrowOptions': {
            'width': 6,
            'height': 10,
            'space': 80
          },
          'lineCap': 'round',
          'lineJoin': 'round',
          'borderWidth': 3,
          'borderColor': '#FFFFFF'
        })
      },
      geometries: geometries
    })
  }

  // 5. 自动调整地图视野
  if (markers.length > 0) {
    const bounds = new TMap.LatLngBounds()
    markers.forEach(m => bounds.extend(m.position))
    map.fitBounds(bounds, { padding: 120 })
  }

  // 6. 渲染文本标签 (MultiLabel) - 解决 MultiMarker 标签不显示的问题
  if (markers.length > 0) {
    const labelGeometries = markers.map((m, idx) => {
       // 从 label.content 中提取或重新构建文本
       // m.label.content 格式为 "[1] 地点名"
       return {
          id: `label-${idx}`,
          styleId: 'label_blue',
          position: m.position,
          content: m.label.content
       }
    })

    new TMap.MultiLabel({
      id: 'label-layer',
      map: map,
      styles: {
        'label_blue': new TMap.LabelStyle({
          color: '#2c3e50', // Deep Blue-Grey (Comfortable dark text)
          showBorder: true,
          borderColor: '#ffffff', // White border to blend with bg or use transparency
          backgroundColor: '#ffffff', // White background
          padding: [5, 10], // Slightly more compact
          borderRadius: 3, // Softer corners
          fontSize: 13, // Standard readable size
          fontWeight: '600', // Semi-bold
          lineHeight: 18,
          opacity: 0.95,
          offset: { x: 0, y: -42 },
          boxShadow: '0 2px 8px rgba(0, 0, 0, 0.15)' // Softer shadow
        })
      },
      geometries: labelGeometries
    })
  }
}

onUnmounted(() => {
  if (map) map.destroy()
})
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
  grid-template-columns: 1fr 1.5fr;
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

.tech-slider {
  margin-top: 5px;
}

.price-labels {
  display: flex;
  justify-content: space-between;
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.85rem;
  margin-top: 4px;
}

.tech-form :deep(.el-slider__runway) {
  background-color: rgba(255, 255, 255, 0.1);
}

.tech-form :deep(.el-slider__bar) {
  background: linear-gradient(90deg, #667eea, #f093fb);
}

.tech-form :deep(.el-slider__button) {
  border: 2px solid #667eea;
  background-color: #fff;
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

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.plan-tag {
  background: rgba(102, 126, 234, 0.2);
  color: #a0c4ff;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  border: 1px solid rgba(102, 126, 234, 0.3);
}

.plans-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
}

.plan-item {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.plan-item:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.07);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  border-color: rgba(102, 126, 234, 0.4);
}

.plan-item.active {
  background: linear-gradient(145deg, rgba(102, 126, 234, 0.15), rgba(161, 140, 209, 0.05));
  border: 1px solid #667eea;
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.3);
}

.plan-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: #fff;
  font-size: 0.75rem;
  font-weight: 700;
  padding: 4px 12px;
  border-bottom-left-radius: 12px;
  box-shadow: -2px 2px 10px rgba(255, 215, 0, 0.3);
  z-index: 2;
}

.plan-content-wrapper {
  padding: 1.5rem;
}

.plan-header-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.plan-icon-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 1.1rem;
  box-shadow: 0 4px 10px rgba(102, 126, 234, 0.4);
}

.plan-name {
  font-size: 1.2rem;
  font-weight: 600;
  color: #fff;
  margin: 0;
  letter-spacing: 0.5px;
}

.plan-summary {
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 3em; /* Approximate height for 2 lines */
}

.plan-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 1rem;
}

.plan-meta {
  font-size: 0.85rem;
  color: rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 8px;
  border-radius: 4px;
}

.view-btn {
  font-size: 0.9rem;
  color: #667eea;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: transform 0.2s;
}

.plan-item:hover .view-btn {
  transform: translateX(3px);
  color: #f093fb;
}

/* 详细计划样式 */
.plan-details-section {
  margin-top: 2rem;
  padding: 2rem;
}

.day-group {
  margin-bottom: 2.5rem;
}

.day-header {
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
}

.day-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0.4rem 1.2rem;
  border-radius: 20px;
  font-weight: 600;
  color: #fff;
  font-size: 0.9rem;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.day-date {
  margin-left: 1rem;
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.9rem;
}

.attractions-timeline {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.attraction-detail-card {
  padding: 1.5rem;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.attraction-detail-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(102, 126, 234, 0.4);
}

.attr-time-tag {
  display: inline-block;
  font-size: 0.75rem;
  color: #f093fb;
  border: 1px solid rgba(240, 147, 251, 0.4);
  padding: 2px 8px;
  border-radius: 4px;
}

.attr-name {
  color: #fff;
  font-size: 1.2rem;
  font-weight: 600;
  margin: 0.5rem 0;
}

.attr-display-text {
  color: #fff;
  font-size: 1rem;
  margin-bottom: 0.8rem;
  line-height: 1.5;
  background: rgba(255, 255, 255, 0.05);
  padding: 0.8rem;
  border-radius: 6px;
}

.attr-location {
  color: #667eea;
  font-size: 0.85rem;
  margin-bottom: 0.5rem;
}

.attr-desc {
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.95rem;
  line-height: 1.6;
}

.attr-transport {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #f093fb;
  font-size: 0.85rem;
  background: rgba(240, 147, 251, 0.1);
  padding: 0.5rem 1rem;
  border-radius: 8px;
  width: fit-content;
  margin-top: 1rem;
}

.plan-notes {
  margin-top: 3rem;
  padding: 1.5rem;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 12px;
  border: 1px dashed rgba(102, 126, 234, 0.3);
}

.notes-title {
  color: #667eea;
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.notes-list {
  padding-left: 1.2rem;
  color: rgba(255, 255, 255, 0.7);
  font-size: 0.9rem;
  line-height: 1.8;
}

.tech-button {
  width: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
  font-weight: 600;
  height: 50px !important;
}

.tech-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

@media (max-width: 1024px) {
  .plan-layout {
    grid-template-columns: 1fr;
  }
}
</style>
