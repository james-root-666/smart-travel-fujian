// 应用配置
export default {
  // API基础地址
  apiBaseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  
  // 腾讯地图配置
  tencentMap: {
    key: '7L6BZ-EZL34-LGFU3-K22XI-C3QU5-N4BI6',
    apiUrl: 'https://map.qq.com/api/gljs?v=1.exp'
  }
}

