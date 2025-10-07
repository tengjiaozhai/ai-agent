<template>
  <div class="chat-container">
    <!-- 顶部导航栏 -->
    <header class="chat-header">
      <button class="back-btn" @click="goBack">
        <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
      </button>
      <div class="header-info">
        <h1 class="header-title">AI 恋爱大师</h1>
        <p class="header-subtitle">{{ chatId }}</p>
      </div>
      <button class="new-chat-btn" @click="createNewChat">
        <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
            d="M12 4v16m8-8H4" />
        </svg>
      </button>
    </header>

    <!-- 聊天记录区域 -->
    <div class="chat-messages" ref="messagesContainer">
      <div v-if="messages.length === 0" class="empty-state">
        <div class="empty-icon">💝</div>
        <p class="empty-text">你好！我是 AI 恋爱大师</p>
        <p class="empty-desc">有什么情感问题可以问我哦～</p>
      </div>
      
      <div
        v-for="(message, index) in messages"
        :key="index"
        :class="['message-item', message.role]"
      >
        <div class="message-avatar">
          <span v-if="message.role === 'user'">👤</span>
          <span v-else>💝</span>
        </div>
        <div class="message-content">
          <div class="message-bubble">
            {{ message.content }}
          </div>
          <div class="message-time">{{ message.time }}</div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="isLoading" class="message-item assistant">
        <div class="message-avatar">💝</div>
        <div class="message-content">
          <div class="message-bubble loading">
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
          </div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="chat-input-container">
      <div class="input-wrapper">
        <textarea
          v-model="inputMessage"
          @keydown.enter.exact.prevent="sendMessage"
          placeholder="输入你的问题..."
          rows="1"
          class="chat-input"
          :disabled="isLoading"
        ></textarea>
        <button
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isLoading"
          class="send-btn"
        >
          <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
              d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { chatWithLoveApp, generateChatId } from '@/api/ai'
import MessageContent from '@/components/MessageContent.vue'

const router = useRouter()
const messagesContainer = ref(null)
const inputMessage = ref('')
const messages = ref([])
const isLoading = ref(false)
const chatId = ref('')
const currentEventSource = ref(null)

// 初始化聊天 ID
onMounted(() => {
  chatId.value = generateChatId()
})

// 组件销毁时关闭连接
onBeforeUnmount(() => {
  if (currentEventSource.value) {
    currentEventSource.value.close()
  }
})

// 返回首页
const goBack = () => {
  if (currentEventSource.value) {
    currentEventSource.value.close()
  }
  router.push('/')
}

// 创建新会话
const createNewChat = () => {
  if (currentEventSource.value) {
    currentEventSource.value.close()
  }
  chatId.value = generateChatId()
  messages.value = []
  inputMessage.value = ''
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 格式化时间
const formatTime = () => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
}

// 格式化AI返回的数据
const formatAIResponse = (rawData) => {
  console.log('开始格式化，原始数据长度：', rawData.length)
  console.log('原始数据前200字符：', rawData.substring(0, 200))
  
  // 过滤掉不需要显示的内容
  const lines = rawData.split('\n')
  const filteredLines = []

  for (const line of lines) {
    const trimmedLine = line.trim()

    // 跳过空行
    if (!trimmedLine) continue

    // 跳过任务结束信息（精确匹配）
    if (trimmedLine.includes('doTerminate') && trimmedLine.includes('任务结束')) {
      console.log('跳过任务结束信息：', trimmedLine)
      filteredLines.push(trimmedLine)
      continue
    }

    // 处理 Step 信息（提取实际内容）- 支持两种格式
    // 格式1: data:Step 1: 内容
    // 格式2: Step 1: 内容
    const stepMatch = trimmedLine.match(/^(?:data:)?Step \d+: (.+)/)
    if (stepMatch && stepMatch[1]) {
      console.log('提取 Step 内容：', stepMatch[1].substring(0, 100))
      filteredLines.push(stepMatch[1])
      continue
    }

    // 提取实际内容（移除 data: 前缀）
    let content = trimmedLine
    if (content.startsWith('data:')) {
      content = content.substring(5).trim()
    }

    if (content) {
      console.log('添加普通内容：', content.substring(0, 50))
      filteredLines.push(content)
    }
  }

  console.log('格式化完成，共', filteredLines.length, '行')
  const result = filteredLines.join('\n\n')
  console.log('最终结果长度：', result.length)
  return result
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return

  const userMessage = inputMessage.value.trim()

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: userMessage,
    time: formatTime()
  })

  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  // 准备接收 AI 回复
  const aiMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    time: formatTime()
  })

  let rawBuffer = ''

  try {
    // 调用 SSE 接口
    currentEventSource.value = chatWithLoveApp(
      userMessage,
      chatId.value,
      // onMessage
      (data) => {
        // 累积原始数据
        rawBuffer += data

        // 格式化并显示
        const formatted = formatAIResponse(rawBuffer)
        messages.value[aiMessageIndex].content = formatted
        scrollToBottom()
      },
      // onError
      (error) => {
        console.error('聊天错误：', error)
        console.log('当前内容长度：', messages.value[aiMessageIndex].content.length)
        console.log('rawBuffer 长度：', rawBuffer.length)
        
        // 确保最后一次格式化的内容被保留
        if (rawBuffer) {
          const formatted = formatAIResponse(rawBuffer)
          if (formatted) {
            messages.value[aiMessageIndex].content = formatted
          }
        }
        
        // 如果已经接收到部分内容，保留已有内容并追加错误信息
        if (messages.value[aiMessageIndex].content) {
          messages.value[aiMessageIndex].content += '\n\n❌ 后续处理出错：' + error.message
        } else {
          messages.value[aiMessageIndex].content = '❌ 连接失败，请检查后端服务是否正常运行'
        }
        isLoading.value = false
        currentEventSource.value = null
      },
      // onComplete
      () => {
        console.log('连接完成，当前内容长度：', messages.value[aiMessageIndex].content.length)
        console.log('rawBuffer 长度：', rawBuffer.length)
        
        // 确保最后一次格式化的内容被保留
        if (rawBuffer) {
          const formatted = formatAIResponse(rawBuffer)
          if (formatted) {
            messages.value[aiMessageIndex].content = formatted
          }
        }
        
        // 如果没有接收到任何内容，显示提示
        if (!messages.value[aiMessageIndex].content) {
          messages.value[aiMessageIndex].content = '（未收到回复）'
        }
        isLoading.value = false
        currentEventSource.value = null
      }
    )
  } catch (error) {
    console.error('发送消息失败：', error)
    messages.value[aiMessageIndex].content = '❌ 发送消息失败，请重试'
    isLoading.value = false
  }
}
</script>

<style scoped>
.chat-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7fafc;
}

/* 顶部导航栏 */
.chat-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 1rem 1.5rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.back-btn,
.new-chat-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 0.5rem;
  padding: 0.5rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.back-btn:hover,
.new-chat-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.back-btn .icon,
.new-chat-btn .icon {
  width: 24px;
  height: 24px;
  color: white;
}

.header-info {
  flex: 1;
  text-align: center;
}

.header-title {
  font-size: 1.25rem;
  font-weight: bold;
  margin-bottom: 0.25rem;
}

.header-subtitle {
  font-size: 0.75rem;
  opacity: 0.8;
}

/* 聊天记录区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.empty-state {
  text-align: center;
  padding: 3rem 1rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-text {
  font-size: 1.25rem;
  font-weight: bold;
  color: #2d3748;
  margin-bottom: 0.5rem;
}

.empty-desc {
  font-size: 0.95rem;
  color: #718096;
}

.message-item {
  display: flex;
  gap: 0.75rem;
  animation: fadeIn 0.3s ease-in;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  flex-shrink: 0;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  max-width: 70%;
}

.message-item.user .message-content {
  align-items: flex-end;
}

.message-bubble {
  background: white;
  padding: 0.75rem 1rem;
  border-radius: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  word-wrap: break-word;
  white-space: pre-wrap;
  line-height: 1.6;
}

.message-item.user .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-time {
  font-size: 0.75rem;
  color: #a0aec0;
  padding: 0 0.5rem;
}

/* 加载动画 */
.message-bubble.loading {
  display: flex;
  gap: 0.25rem;
  padding: 1rem;
}

.loading-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #cbd5e0;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 输入区域 */
.chat-input-container {
  background: white;
  padding: 1rem 1.5rem;
  border-top: 1px solid #e2e8f0;
}

.input-wrapper {
  display: flex;
  gap: 0.75rem;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  padding: 0.75rem 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 1rem;
  font-size: 0.95rem;
  resize: none;
  max-height: 120px;
  font-family: inherit;
  outline: none;
  transition: border-color 0.3s;
}

.chat-input:focus {
  border-color: #667eea;
}

.chat-input:disabled {
  background: #f7fafc;
  cursor: not-allowed;
}

.send-btn {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 50%;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.send-btn .icon {
  width: 20px;
  height: 20px;
}

@media (max-width: 768px) {
  .message-content {
    max-width: 85%;
  }
  
  .chat-input-container {
    padding: 0.75rem 1rem;
  }
}
</style>
