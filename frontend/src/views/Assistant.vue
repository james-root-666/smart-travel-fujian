<template>
  <Layout>
    <div class="assistant-page">
      <div class="tech-background"></div>
      <div class="animated-particles"></div>
      <div class="container">
        <div class="page-header">
          <h1 class="page-title">
            <span class="title-icon">🤖</span>
            <span class="title-text">智能助手</span>
          </h1>
          <p class="page-subtitle">24小时在线，为您解答旅行疑问</p>
        </div>

        <div class="chat-container tech-card">
          <div class="chat-messages" ref="messagesRef">
            <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message', msg.type]"
            >
              <div class="message-avatar">
                <span v-if="msg.type === 'user'">👤</span>
                <span v-else>🤖</span>
              </div>
              <div class="message-content">
                <div class="message-text">
                  <template v-if="msg.content">{{ msg.content }}</template>
                  <div v-else-if="msg.type === 'assistant' && loading" class="thinking-dots">
                    <span>.</span><span>.</span><span>.</span>
                    <span class="thinking-text">思考中</span>
                  </div>
                </div>
                <div class="message-time">{{ formatTime(msg.time) }}</div>
              </div>
            </div>
          </div>

          <div class="chat-input">
            <div class="input-hints">
              <span class="hint-label">💡 您可以问我：</span>
              <div class="hint-tags">
                <span 
                  v-for="(hint, index) in hints" 
                  :key="index"
                  class="hint-tag"
                  @click="selectHint(hint)"
                >
                  {{ hint }}
                </span>
              </div>
            </div>
            <div class="input-wrapper">
            <el-input
              v-model="inputMessage"
              placeholder="输入您的问题..."
              size="large"
              class="tech-input"
              @keyup.enter="sendMessage"
              :disabled="loading"
            >
              <template #append>
                <el-button
                  type="primary"
                  :loading="loading"
                  @click="sendMessage"
                  class="send-button"
                    :disabled="!inputMessage.trim() || loading"
                >
                    <span v-if="!loading">🚀 发送</span>
                    <span v-else>发送中...</span>
                </el-button>
              </template>
            </el-input>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import Layout from '../components/Layout.vue'
import { travelService } from '../services/travelService'
import { ElMessage } from 'element-plus'

const messages = ref([
  {
    type: 'assistant',
    content: '您好！我是闽韵云图的AI助手，可以为您解答关于福建旅游的任何问题。',
    time: new Date()
  }
])
const inputMessage = ref('')
const loading = ref(false)
const messagesRef = ref(null)
const hints = ref([
  '推荐景点',
  '行程规划',
  '美食推荐',
  '交通指南',
  '住宿建议',
  '天气查询'
])

const selectHint = (hint) => {
  inputMessage.value = hint
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || loading.value) return

  const userMessage = {
    type: 'user',
    content: inputMessage.value,
    time: new Date()
  }
  messages.value.push(userMessage)
  
  const question = inputMessage.value
  inputMessage.value = ''
  loading.value = true

  // 先添加一个空的 AI 消息，用于后面填充流式内容
  const assistantMessage = {
    type: 'assistant',
    content: '',
    time: new Date()
  }
  messages.value.push(assistantMessage)
  // 获取响应式代理对象，确保修改能触发视图更新
  const reactiveMsg = messages.value[messages.value.length - 1]

  await nextTick()
  scrollToBottom()

  // 缓冲池，用于存储待显示的文字
  let pendingText = ''
  let isTyping = false

  // 打字机逻辑：递归调用，每次取一个字符显示
  const typeNextChar = () => {
    if (pendingText.length > 0) {
      // 取出第一个字符追加到消息中
      reactiveMsg.content += pendingText[0]
      pendingText = pendingText.slice(1)
      
      scrollToBottom()
      
      // 设置打字速度，例如 30ms 一个字
      // 使用 setTimeout 配合 requestAnimationFrame 既保证流畅又不阻塞
      requestAnimationFrame(() => {
        setTimeout(typeNextChar, 30) 
      })
    } else {
      isTyping = false
      // 如果流已结束且队列已空，这里可以做结束处理
    }
  }

  try {
    await travelService.askAssistantStream(question, (chunk) => {
      pendingText += chunk
      // 如果还没开始打字，且缓冲区有内容，开始打字循环
      if (!isTyping && pendingText.length > 0) {
        isTyping = true
        typeNextChar()
      }
    })
    
    // 注意：网络请求结束了，但 pendingText 可能还没打完。
    // 打字机循环会自己一直运行直到 pendingText 为空。
    
  } catch (error) {
    ElMessage.error('发送失败，请稍后重试')
    if (!reactiveMsg.content) {
      reactiveMsg.content = '抱歉，服务暂时不可用，请稍后再试。'
    }
  } finally {
    // 这里只控制输入框状态，不需要等待文字全部打完
    loading.value = false
  }
}

const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const formatTime = (date) => {
  return new Date(date).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  scrollToBottom()
})

onUnmounted(() => {
  // 离开页面时，通知后端清除当前用户的 AI 上下文记忆
  // 这样当用户之后（或者去规划页面）再回来时，不会因为残留的对话上下文而导致混乱（例如一直返回 JSON）
  travelService.clearChatHistory().catch(err => {
    console.error('Failed to clear chat memory on unmount:', err)
  })
})
</script>

<style scoped>
.assistant-page {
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
  max-width: 1200px;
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

.chat-container {
  padding: 2rem;
  height: calc(100vh - 300px);
  min-height: 600px;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
  margin-bottom: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.message {
  display: flex;
  gap: 1rem;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  flex-shrink: 0;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
}

.message.user .message-avatar {
  background: rgba(118, 75, 162, 0.2);
  border-color: rgba(118, 75, 162, 0.4);
}

.message-content {
  max-width: 70%;
  background: rgba(255, 255, 255, 0.05);
  padding: 1rem 1.5rem;
  border-radius: 16px;
  border: 1px solid rgba(102, 126, 234, 0.3);
}

.message.user .message-content {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  border-color: rgba(102, 126, 234, 0.5);
}

.message-text {
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
  margin-bottom: 0.5rem;
  white-space: pre-wrap;
}

.message-time {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.5);
}

/* 思考中动画 */
.thinking-dots {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #a0aec0;
  font-size: 1.2rem;
  font-weight: bold;
}

.thinking-dots span {
  animation: thinking 1.4s infinite both;
}

.thinking-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.thinking-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

.thinking-text {
  font-size: 0.9rem;
  margin-left: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-weight: normal;
}

@keyframes thinking {
  0% { opacity: 0.2; transform: translateY(0); }
  20% { opacity: 1; transform: translateY(-5px); }
  100% { opacity: 0.2; transform: translateY(0); }
}

.chat-input {
  margin-top: auto;
}

.input-wrapper {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
  display: flex;
  align-items: stretch;
}

.input-wrapper:hover {
  border-color: rgba(102, 126, 234, 0.5);
}

.input-wrapper:focus-within {
  border-color: rgba(102, 126, 234, 0.8);
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

/* 确保输入框组没有额外的边框和白色背景 */
.input-wrapper :deep(.el-input-group) {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
  display: flex;
  width: 100%;
}

.input-wrapper :deep(.el-input-group__wrapper) {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
}

.input-wrapper {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
}

.input-wrapper:hover {
  border-color: rgba(102, 126, 234, 0.5);
}

.input-wrapper:focus-within {
  border-color: rgba(102, 126, 234, 0.8);
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

/* 确保输入框组没有额外的边框 */
.input-wrapper :deep(.el-input-group) {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
}

.input-hints {
  margin-bottom: 1rem;
  padding: 1rem;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.hint-label {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.9rem;
  margin-bottom: 0.75rem;
  font-weight: 500;
}

.hint-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.hint-tag {
  padding: 0.5rem 1rem;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.4);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
}

.hint-tag:hover {
  background: rgba(102, 126, 234, 0.4);
  border-color: rgba(102, 126, 234, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.hint-tag:active {
  transform: translateY(0);
}

/* 输入框组整体样式 - 去掉所有白色边框 */
.tech-input :deep(.el-input-group) {
  border-radius: 0 !important;
  overflow: hidden;
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
  display: flex;
  align-items: stretch;
}

/* 输入框包装器 - 去掉白色边框 */
.tech-input :deep(.el-input__wrapper) {
  background: transparent !important;
  border: none !important;
  border-right: none !important;
  transition: all 0.3s ease;
  border-radius: 0 !important;
  box-shadow: none !important;
  flex: 1;
}

.tech-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(102, 126, 234, 0.5) !important;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1) !important;
}

.tech-input :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(102, 126, 234, 0.8) !important;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2) !important;
}

.tech-input :deep(.el-input__inner) {
  color: rgba(255, 255, 255, 0.9) !important;
}

/* 去掉输入框 append 部分的边框和背景 */
.tech-input :deep(.el-input-group__append) {
  background: transparent !important;
  border: none !important;
  border-left: none !important;
  padding: 0 !important;
  margin: 0 !important;
  box-shadow: none !important;
}

.tech-input :deep(.el-input-group__append .el-button) {
  margin: 0 !important;
  border-radius: 0 8px 8px 0 !important;
  height: 100% !important;
  border: none !important;
  border-left: none !important;
}

.send-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%) !important;
  border: none !important;
  border-left: none !important;
  border-right: none !important;
  border-top: none !important;
  border-bottom: none !important;
  font-weight: 600;
  padding: 0 2rem !important;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  color: #ffffff !important;
  box-shadow: none !important;
  height: 100% !important;
  outline: none !important;
}

.send-button:focus,
.send-button:focus-visible {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

.send-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.send-button:hover::before {
  left: 100%;
}

.send-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4) !important;
  background: linear-gradient(135deg, #7c8ef0 0%, #8a5fb8 50%, #f5a5ff 100%) !important;
  border: none !important;
}

.send-button:active {
  transform: translateY(0);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3) !important;
}

.send-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%) !important;
}

.send-button:disabled:hover {
  transform: none;
  box-shadow: none !important;
}

.send-button:focus {
  border: none !important;
  outline: none !important;
}

@media (max-width: 1024px) {
  .container {
    padding: 0 1.5rem;
  }
  .chat-container {
    height: calc(100vh - 250px);
  }
}

@media (max-width: 768px) {
  .assistant-page {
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
  .chat-container {
    height: calc(100vh - 200px);
    min-height: 500px;
    padding: 1.5rem;
  }
  .chat-messages {
    padding: 0.75rem;
    gap: 1rem;
  }
  .message-content {
    max-width: 85%;
    padding: 0.75rem 1rem;
  }
  .message-avatar {
    width: 35px;
    height: 35px;
    font-size: 1.2rem;
  }
  .input-hints {
    padding: 0.75rem;
    margin-bottom: 0.75rem;
  }
  .hint-label {
    font-size: 0.85rem;
    margin-bottom: 0.5rem;
  }
  .hint-tag {
    padding: 0.4rem 0.8rem;
    font-size: 0.8rem;
  }
  .input-wrapper {
    border-radius: 6px;
  }
  .send-button {
    padding: 0 1.5rem !important;
    font-size: 0.9rem;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 1.5rem;
    flex-direction: column;
  }
  .chat-container {
    padding: 1rem;
    min-height: 400px;
  }
  .message-content {
    max-width: 90%;
    padding: 0.6rem 0.8rem;
  }
  .message-text {
    font-size: 0.9rem;
  }
  .hint-tags {
    gap: 0.4rem;
  }
  .hint-tag {
    padding: 0.35rem 0.7rem;
    font-size: 0.75rem;
  }
}
</style>
