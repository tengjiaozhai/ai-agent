/**
 * SSE (Server-Sent Events) 工具类
 * 用于处理服务端推送的流式数据
 */

export class SSEClient {
  constructor(url, options = {}) {
    this.url = url
    this.options = options
    this.eventSource = null
    this.onMessageCallback = null
    this.onErrorCallback = null
    this.onCompleteCallback = null
  }

  /**
   * 连接 SSE
   */
  connect() {
    try {
      this.eventSource = new EventSource(this.url)

      this.eventSource.onmessage = (event) => {
        if (this.onMessageCallback) {
          this.onMessageCallback(event.data)
        }
      }

      this.eventSource.onerror = (error) => {
        console.error('SSE 连接错误：', error)
        if (this.onErrorCallback) {
          this.onErrorCallback(error)
        }
        this.close()
      }

      // 监听自定义事件（如果后端发送了命名事件）
      this.eventSource.addEventListener('complete', () => {
        if (this.onCompleteCallback) {
          this.onCompleteCallback()
        }
        this.close()
      })

    } catch (error) {
      console.error('创建 SSE 连接失败：', error)
      if (this.onErrorCallback) {
        this.onErrorCallback(error)
      }
    }
  }

  /**
   * 设置消息回调
   */
  onMessage(callback) {
    this.onMessageCallback = callback
    return this
  }

  /**
   * 设置错误回调
   */
  onError(callback) {
    this.onErrorCallback = callback
    return this
  }

  /**
   * 设置完成回调
   */
  onComplete(callback) {
    this.onCompleteCallback = callback
    return this
  }

  /**
   * 关闭连接
   */
  close() {
    if (this.eventSource) {
      this.eventSource.close()
      this.eventSource = null
    }
  }
}

/**
 * 使用 fetch API 实现 SSE（作为备选方案）
 */
export async function fetchSSE(url, options = {}) {
  const {
    onMessage,
    onError,
    onComplete,
    signal
  } = options

  try {
    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Accept': 'text/event-stream',
      },
      signal
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()

    while (true) {
      const { done, value } = await reader.read()
      
      if (done) {
        if (onComplete) {
          onComplete()
        }
        break
      }

      const text = decoder.decode(value, { stream: true })
      const lines = text.split('\n')

      for (const line of lines) {
        if (line.startsWith('data: ')) {
          const data = line.substring(6)
          if (onMessage && data.trim()) {
            onMessage(data)
          }
        }
      }
    }
  } catch (error) {
    console.error('Fetch SSE 错误：', error)
    if (onError) {
      onError(error)
    }
  }
}
