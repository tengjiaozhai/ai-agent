/**
 * AI 相关接口
 */

const BASE_URL = 'http://localhost:8123/api'

/**
 * 生成唯一的聊天 ID
 */
export function generateChatId() {
  return `chat_${Date.now()}_${Math.random().toString(36).substring(2, 9)}`
}

/**
 * AI 恋爱大师 - SSE 聊天接口
 * @param {string} message - 消息内容
 * @param {string} chatId - 聊天 ID
 * @param {Function} onMessage - 接收消息的回调函数
 * @param {Function} onError - 错误回调函数
 * @param {Function} onComplete - 完成回调函数
 * @returns {EventSource} EventSource 实例，可用于关闭连接
 */
export function chatWithLoveApp(message, chatId, onMessage, onError, onComplete) {
  const url = `${BASE_URL}/ai/love_app/chat/sse_emitter?message=${encodeURIComponent(message)}&chatId=${encodeURIComponent(chatId)}`
  
  const eventSource = new EventSource(url)
  let hasReceivedData = false
  let isCompleted = false
  
  eventSource.onopen = () => {
    console.log('SSE 连接已建立')
  }
  
  eventSource.onmessage = (event) => {
    hasReceivedData = true
    if (onMessage && event.data) {
      onMessage(event.data)
    }
  }
  
  eventSource.onerror = (error) => {
    console.error('SSE 连接错误，readyState:', eventSource.readyState, error)
    
    // 立即关闭连接，防止 EventSource 自动重连
    eventSource.close()
    
    // 确保只执行一次回调
    if (!isCompleted) {
      isCompleted = true
      
      // 如果已经接收到数据，说明流正常结束（后端调用了 sseEmitter.complete()）
      // 如果没有接收到数据，说明连接失败（后端调用了 sseEmitter.completeWithError() 或连接失败）
      if (hasReceivedData) {
        console.log('SSE 流传输完成')
        if (onComplete) {
          onComplete()
        }
      } else {
        console.error('SSE 连接失败，未接收到任何数据')
        if (onError) {
          onError(new Error('连接失败，请检查后端服务是否正常运行'))
        }
      }
    }
  }
  
  return eventSource
}

/**
 * AI 超级智能体 - SSE 聊天接口
 * @param {string} message - 消息内容
 * @param {Function} onMessage - 接收消息的回调函数
 * @param {Function} onError - 错误回调函数
 * @param {Function} onComplete - 完成回调函数
 * @returns {EventSource} EventSource 实例，可用于关闭连接
 */
export function chatWithManus(message, onMessage, onError, onComplete) {
  const url = `${BASE_URL}/ai/manus/chat?message=${encodeURIComponent(message)}`
  
  const eventSource = new EventSource(url)
  let hasReceivedData = false
  let isCompleted = false
  
  eventSource.onopen = () => {
    console.log('SSE 连接已建立')
  }
  
  eventSource.onmessage = (event) => {
    hasReceivedData = true
    if (onMessage && event.data) {
      onMessage(event.data)
    }
  }
  
  eventSource.onerror = (error) => {
    console.error('SSE 连接错误，readyState:', eventSource.readyState, error)
    
    // 立即关闭连接，防止 EventSource 自动重连
    eventSource.close()
    
    // 确保只执行一次回调
    if (!isCompleted) {
      isCompleted = true
      
      // 如果已经接收到数据，说明流正常结束（后端调用了 sseEmitter.complete()）
      // 如果没有接收到数据，说明连接失败（后端调用了 sseEmitter.completeWithError() 或连接失败）
      if (hasReceivedData) {
        console.log('SSE 流传输完成')
        if (onComplete) {
          onComplete()
        }
      } else {
        console.error('SSE 连接失败，未接收到任何数据')
        if (onError) {
          onError(new Error('连接失败，请检查后端服务是否正常运行'))
        }
      }
    }
  }
  
  return eventSource
}
