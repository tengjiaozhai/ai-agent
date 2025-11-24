# AI Agent Project

## 简介 (Introduction)

本项目是一个基于 Spring Boot 3.5.6 和 Java 21 构建的 AI Agent 系统。集成了 Spring AI Alibaba、LangChain4j、以及 Model Context Protocol (MCP) 等前沿技术，旨在提供强大的 AI 交互能力，并支持企业微信 (WeCom/QiWei) 的深度集成。

## 技术栈 (Tech Stack)

- **核心框架**: Spring Boot 3.5.6
- **语言**: Java 21
- **AI 框架**:
  - Spring AI Alibaba (DashScope)
  - LangChain4j Community DashScope
- **向量数据库**: PostgreSQL (pgvector) via Spring AI Vector Store
- **协议**: Model Context Protocol (MCP) Client
- **工具库**:
  - Hutool
  - FastJSON
  - Jsoup (Web Scraping)
  - iText (PDF Processing)
  - Knife4j (API Documentation)
  - Lombok

## 项目结构 (Project Structure)

`src/main/java/com/tengjiao/aiagent`

- **advisor**: Spring AI Advisors 相关实现。
- **agent**: AI Agent 的核心逻辑与实现。
- **app**: 应用层逻辑。
- **config**: 全局配置类 (Configuration)。
- **constant**: 常量定义。
- **controller**: RESTful API 接口层。
  - `QiWeiController`: 企微相关接口 (回调、消息发送、客服列表等)。
  - `AiController`: AI 交互接口。
- **entity**: 数据实体对象 (POJO)，如企微回调对象 `QiWeiCallback` 等。
- **rag**: RAG (检索增强生成) 相关实现。
- **service**: 业务逻辑服务层。
  - `QiWeiService`: 企微业务逻辑处理。
- **tools**: Agent 可调用的工具集。

## 主要功能 (Key Features)

### 1. 企业微信集成 (WeCom Integration)

支持企业微信客服消息的接收与回复。

- **回调处理**: `POST /qiwei/callback` (支持 XML 格式)
- **消息发送**: `POST /qiwei/sendMsg`
- **客服列表**: `POST /qiwei/getKfList`
- **Token 获取**: `GET /qiwei/getToken`

### 2. AI 能力 (AI Capabilities)

- 基于 Alibaba DashScope 的大模型接入。
- 支持 RAG (Retrieval-Augmented Generation) 流程。
- 向量数据库存储与检索 (PostgreSQL)。

### 3. MCP 支持

- 集成了 MCP Client，可连接外部 MCP Server 扩展能力。
- 包含 `image-search-mcp` (图像搜索 MCP 服务)。

## 快速开始 (Getting Started)

### 环境要求

- JDK 21+
- Maven 3.x
- PostgreSQL (启用 pgvector 插件)

### 运行项目

```bash
mvn spring-boot:run
```

### API 文档

启动项目后，访问 Knife4j 文档地址 (通常为 `http://localhost:8123/doc.html`) 查看详细接口说明。
