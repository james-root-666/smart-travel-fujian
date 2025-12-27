import api from './api'

export const travelService = {
  // 用户登录
  async getReviews(attractionId) {
    const response = await api.get(`/reviews/attraction/${attractionId}`)
    return response.data
  },

  async addReview(reviewData) {
    const response = await api.post('/reviews', reviewData)
    return response.data
  },

  async login(username, password) {
    const response = await api.post('/auth/login', { username, password })
    return response.data
  },

  // 用户注册
  async register(username, password, email) {
    const response = await api.post('/auth/register', { username, password, email })
    return response.data
  },

  // 获取景区列表
  async getAttractions(params) {
    const response = await api.get('/attractions', { params })
    return response.data
  },

  // 获取景区详情
  async getAttractionDetail(id) {
    const response = await api.get(`/attractions/${id}`)
    return response.data
  },

  // 行程规划
  async planTrip(data) {
    const response = await api.post('/plan/trip', data)
    return response.data
  },

  // 获取我的行程
  async getMyPlans() {
    const response = await api.get('/plan/my-plans')
    return response.data
  },

  // 智能助手问答
  async askAssistant(message) {
    const response = await api.post('/assistant/chat', { message })
    return response.data
  },

  // 智能助手流式问答
  async askAssistantStream(message, onChunk) {
    const token = localStorage.getItem('token')
    const response = await fetch('/api/assistant/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ message })
    })

    if (!response.ok) {
      throw new Error('网络请求错误')
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      const chunk = decoder.decode(value, { stream: true })
      buffer += chunk

      const lines = buffer.split('\n')
      // 保留最后一个可能不完整的行
      buffer = lines.pop()

      for (const line of lines) {
        if (line.trim() === '') continue;

        // Spring WebFlux SSE 默认格式是 "data:内容"
        if (line.startsWith('data:')) {
          const content = line.substring(5) // 去掉 "data:" 5个字符
          // 如果后端发的是 "data:内容", substring后即为"内容"
          // 注意：不需要trim()，否则会吃掉AI生成的缩进和空格
          if (content.startsWith('error:')) {
            throw new Error(content.substring(6)) // 去掉 "error:"
          }
          onChunk(content)
        }
      }
    }
  },

  // 获取聊天历史
  async getChatHistory() {
    const response = await api.get('/assistant/history')
    return response.data
  },

  // 清除聊天上下文记忆
  async clearChatHistory() {
    const response = await api.delete('/assistant/history')
    return response.data
  },

  // 获取首页推荐
  async getRecommendations() {
    const response = await api.get('/recommendations')
    return response.data
  },

  // 更新用户资料
  async updateProfile(data) {
    const response = await api.put('/auth/profile', data)
    return response.data
  },

  // 获取网站统计数据
  async getStatistics() {
    const response = await api.get('/statistics')
    return response.data
  }
}
