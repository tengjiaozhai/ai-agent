# AI Agent 前端项目

基于 Vue3 的 AI 智能助手应用，包含 AI 恋爱大师和 AI 超级智能体两个应用。

## 技术栈

- Vue 3
- Vue Router
- Axios
- Vite
- TailwindCSS

## 开发

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

## 项目结构

```
src/
  ├── api/          # API 接口
  ├── components/   # 公共组件
  ├── views/        # 页面视图
  ├── router/       # 路由配置
  ├── utils/        # 工具函数
  ├── App.vue       # 根组件
  └── main.js       # 入口文件
```

## 功能

1. **主页** - 应用选择页面
2. **AI 恋爱大师** - 提供恋爱咨询服务的聊天机器人
3. **AI 超级智能体** - 多功能智能助手

## 后端接口

- 接口地址：http://localhost:8123/api
- AI 恋爱大师：GET /ai/love_app/chat/sse_emitter
- AI 超级智能体：GET /ai/manus/chat
