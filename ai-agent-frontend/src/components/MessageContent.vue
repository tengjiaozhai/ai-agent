<template>
  <div class="message-content-wrapper">
    <div v-html="formattedContent" class="formatted-content"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'

const props = defineProps({
  content: {
    type: String,
    required: true
  },
  isAI: {
    type: Boolean,
    default: false
  }
})

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true
})

// 格式化内容
const formattedContent = computed(() => {
  if (!props.isAI) {
    // 用户消息直接返回
    return props.content.replace(/\n/g, '<br>')
  }

  let content = props.content
  
  // 识别并高亮不同类型的内容
  
  // 1. 工具调用（绿色背景）
  content = content.replace(
    /工具(\w+)返回结果/g,
    '<span class="tool-call">🔧 工具调用：$1</span>'
  )
  
  // 2. JSON 数据（代码块）
  content = content.replace(
    /{[^}]*}/g,
    (match) => `<pre class="json-block"><code>${escapeHtml(match)}</code></pre>`
  )
  
  // 3. 标题（蓝色加粗）
  content = content.replace(
    /标题:\s*(.+?)(?=\n|$)/g,
    '<h3 class="content-title">📄 $1</h3>'
  )
  
  // 4. 描述（灰色）
  content = content.replace(
    /描述:\s*(.+?)(?=\n|$)/g,
    '<p class="content-desc">📝 $1</p>'
  )
  
  // 5. 正文标记（橙色）
  content = content.replace(
    /正文:/g,
    '<div class="content-body-label">📖 正文内容：</div>'
  )
  
  // 6. URL 链接（可点击）
  content = content.replace(
    /(https?:\/\/[^\s]+)/g,
    '<a href="$1" target="_blank" class="content-link">🔗 $1</a>'
  )
  
  // 7. 错误信息高亮（红色背景）
  content = content.replace(
    /(Error [^"\n]+)/g,
    '<span class="error-inline">⚠️ $1</span>'
  )
  
  // 8. 成功信息高亮（绿色背景）
  content = content.replace(
    /(successfully|成功)/gi,
    '<span class="success-inline">✅ $1</span>'
  )
  
  try {
    content = marked.parse(content)
  } catch (e) {
    console.error('Markdown 解析失败:', e)
  }
  
  return content
})

// HTML 转义
const escapeHtml = (text) => {
  const map = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#039;'
  }
  return text.replace(/[&<>"']/g, m => map[m])
}
</script>

<style scoped>
.message-content-wrapper {
  width: 100%;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

.formatted-content {
  line-height: 1.6;
  color: #2d3748;
}

/* 工具调用样式 */
.formatted-content :deep(.tool-call) {
  display: inline-block;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 0.5rem;
  font-weight: 600;
  font-size: 0.9rem;
  margin: 0.5rem 0;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

/* JSON 代码块 */
.formatted-content :deep(.json-block) {
  background: #f7fafc;
  border-left: 4px solid #4299e1;
  padding: 0.75rem;
  border-radius: 0.375rem;
  overflow-x: auto;
  margin: 0.75rem 0;
  font-size: 0.85rem;
}

.formatted-content :deep(.json-block code) {
  color: #2d3748;
  font-family: 'Monaco', 'Menlo', 'Courier New', monospace;
}

/* 标题样式 */
.formatted-content :deep(.content-title) {
  color: #2b6cb0;
  font-size: 1.1rem;
  font-weight: bold;
  margin: 1rem 0 0.5rem 0;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #bee3f8;
}

/* 描述样式 */
.formatted-content :deep(.content-desc) {
  color: #718096;
  font-size: 0.95rem;
  margin: 0.5rem 0;
  font-style: italic;
}

/* 正文标签 */
.formatted-content :deep(.content-body-label) {
  color: #ed8936;
  font-weight: 600;
  margin: 1rem 0 0.5rem 0;
  font-size: 1rem;
}

/* 链接样式 */
.formatted-content :deep(.content-link) {
  color: #4299e1;
  text-decoration: none;
  border-bottom: 1px dashed #4299e1;
  transition: all 0.3s;
  word-break: break-all;
}

.formatted-content :deep(.content-link:hover) {
  color: #2b6cb0;
  border-bottom-style: solid;
}

/* Markdown 渲染样式 */
.formatted-content :deep(h1),
.formatted-content :deep(h2),
.formatted-content :deep(h3) {
  margin-top: 1.5rem;
  margin-bottom: 0.75rem;
  font-weight: bold;
  line-height: 1.3;
}

.formatted-content :deep(h1) {
  font-size: 1.5rem;
  color: #1a202c;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 0.5rem;
}

.formatted-content :deep(h2) {
  font-size: 1.3rem;
  color: #2d3748;
}

.formatted-content :deep(h3) {
  font-size: 1.1rem;
  color: #4a5568;
}

.formatted-content :deep(p) {
  margin: 0.75rem 0;
}

.formatted-content :deep(ul),
.formatted-content :deep(ol) {
  margin: 0.75rem 0;
  padding-left: 2rem;
}

.formatted-content :deep(li) {
  margin: 0.5rem 0;
}

.formatted-content :deep(code) {
  background: #f7fafc;
  color: #e53e3e;
  padding: 0.2rem 0.4rem;
  border-radius: 0.25rem;
  font-size: 0.9em;
  font-family: 'Monaco', 'Menlo', 'Courier New', monospace;
}

.formatted-content :deep(pre) {
  background: #2d3748;
  color: #e2e8f0;
  padding: 1rem;
  border-radius: 0.5rem;
  overflow-x: auto;
  margin: 1rem 0;
}

.formatted-content :deep(pre code) {
  background: transparent;
  color: inherit;
  padding: 0;
}

.formatted-content :deep(blockquote) {
  border-left: 4px solid #cbd5e0;
  padding-left: 1rem;
  margin: 1rem 0;
  color: #718096;
  font-style: italic;
}

.formatted-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 1rem 0;
}

.formatted-content :deep(th),
.formatted-content :deep(td) {
  border: 1px solid #e2e8f0;
  padding: 0.5rem;
  text-align: left;
}

.formatted-content :deep(th) {
  background: #f7fafc;
  font-weight: 600;
}

.formatted-content :deep(tr:hover) {
  background: #f7fafc;
}

.formatted-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 0.5rem;
  margin: 1rem 0;
}

.formatted-content :deep(hr) {
  border: none;
  border-top: 2px solid #e2e8f0;
  margin: 1.5rem 0;
}

/* 错误信息样式 - 块级 */
.formatted-content :deep(.error-message) {
  background: linear-gradient(135deg, #fed7d7 0%, #feb2b2 100%);
  border: 2px solid #e53e3e;
  border-radius: 0.5rem;
  padding: 0.75rem 1rem;
  margin: 1rem 0;
  color: #c53030;
  font-weight: 600;
  font-size: 0.9rem;
  box-shadow: 0 2px 8px rgba(229, 62, 62, 0.2);
  border-left: 4px solid #e53e3e;
}

/* 错误信息样式 - 行内 */
.formatted-content :deep(.error-inline) {
  background: #fed7d7;
  color: #c53030;
  padding: 0.2rem 0.5rem;
  border-radius: 0.25rem;
  font-weight: 600;
  border: 1px solid #fc8181;
}

/* 成功信息样式 - 行内 */
.formatted-content :deep(.success-inline) {
  background: #c6f6d5;
  color: #22543d;
  padding: 0.2rem 0.5rem;
  border-radius: 0.25rem;
  font-weight: 600;
  border: 1px solid #68d391;
}
</style>
