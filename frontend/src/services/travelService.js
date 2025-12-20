import api from './api'

export const travelService = {
  // 用户登录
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

  // 获取聊天历史
  async getChatHistory() {
    const response = await api.get('/assistant/history')
    return response.data
  }
}
