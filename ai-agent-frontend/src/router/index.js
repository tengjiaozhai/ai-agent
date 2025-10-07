import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import LoveAppChat from '../views/LoveAppChat.vue'
import ManusChat from '../views/ManusChat.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { title: 'AI Agent - 首页' }
  },
  {
    path: '/love-app',
    name: 'LoveApp',
    component: LoveAppChat,
    meta: { title: 'AI 恋爱大师' }
  },
  {
    path: '/manus',
    name: 'Manus',
    component: ManusChat,
    meta: { title: 'AI 超级智能体' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 更新页面标题
router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title
  }
  next()
})

export default router
