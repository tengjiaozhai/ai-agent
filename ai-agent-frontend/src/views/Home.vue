<template>
  <div class="home-container">
    <div class="content">
      <h1 class="title">AI Agent 智能助手</h1>
      <p class="subtitle">选择一个应用开始对话</p>
      
      <div class="apps-grid">
        <!-- AI 恋爱大师 -->
        <div class="app-card" @click="goToApp('/love-app')">
          <div class="app-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
            </svg>
          </div>
          <h2 class="app-name">AI 恋爱大师</h2>
          <p class="app-desc">专业的恋爱情感咨询顾问，帮你解决感情问题</p>
          <div class="app-tags">
            <span class="tag">情感咨询</span>
            <span class="tag">恋爱指导</span>
          </div>
        </div>

        <!-- AI 超级智能体 -->
        <div class="app-card" @click="goToApp('/manus')">
          <div class="app-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <svg class="icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
            </svg>
          </div>
          <h2 class="app-name">AI 超级智能体</h2>
          <p class="app-desc">多功能智能助手，为你提供全方位的智能服务</p>
          <div class="app-tags">
            <span class="tag">智能问答</span>
            <span class="tag">多功能</span>
          </div>
        </div>
      </div>

      <footer class="footer">
        <p>Powered by AI Agent © 2025</p>
      </footer>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goToApp = (path) => {
  router.push(path)
}
</script>

<style scoped>
.home-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.content {
  max-width: 1200px;
  width: 100%;
}

.title {
  font-size: 3.5rem;
  font-weight: bold;
  color: white;
  text-align: center;
  margin-bottom: 1rem;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.subtitle {
  font-size: 1.25rem;
  color: rgba(255, 255, 255, 0.9);
  text-align: center;
  margin-bottom: 3rem;
}

.apps-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.app-card {
  background: white;
  border-radius: 1rem;
  padding: 2rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.app-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.app-icon {
  width: 80px;
  height: 80px;
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.icon {
  width: 40px;
  height: 40px;
  color: white;
}

.app-name {
  font-size: 1.5rem;
  font-weight: bold;
  color: #1a202c;
  margin-bottom: 0.75rem;
}

.app-desc {
  font-size: 0.95rem;
  color: #718096;
  line-height: 1.6;
  margin-bottom: 1.25rem;
}

.app-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.tag {
  background: #edf2f7;
  color: #4a5568;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  font-size: 0.85rem;
  font-weight: 500;
}

.footer {
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .title {
    font-size: 2.5rem;
  }
  
  .apps-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}
</style>
