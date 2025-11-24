# 智能晚餐助手设计文档 (Dinner Assistant Design Doc)

## 1. 项目背景与目标

设计一个能够通过对话持续学习用户饮食习惯的智能助手。系统不依赖预设的通用知识库，而是将**用户对话**作为核心知识来源。通过向量数据库存储对话记忆，实现对每一位用户个性化口味的精准捕捉与推荐。

**核心理念**：

- **对话即学习**：每一次交互都是系统完善用户画像的机会。
- **千人千面**：严格区分不同用户的偏好数据。
- **长期记忆**：利用向量数据库持久化存储用户习惯。

## 2. 系统架构 (System Architecture)

### 2.1 逻辑架构

系统主要由三个核心模块组成：

1.  **交互层 (Interaction Layer)**: 处理用户输入，维护短期会话上下文。
2.  **记忆层 (Memory Layer)**: 基于 PgVector 的向量存储，负责长期记忆的读写。
3.  **认知层 (Cognitive Layer)**: 基于 LLM 的核心处理单元，负责意图识别、偏好提取和回复生成。

### 2.2 技术栈

- **Framework**: Spring Boot + Spring AI Alibaba
- **LLM**: Qwen (通义千问) via DashScope
- **Vector Store**: PostgreSQL (pgvector)
- **Orchestration**: Spring AI Advisors / LangChain4j

## 3. 核心机制设计

### 3.1 用户隔离机制 (User Isolation)

为了“分得清每一位用户的习惯”，系统必须在存储和检索时严格界定数据边界。

- **实现方案**: 利用向量数据库的 **Metadata Filtering (元数据过滤)**。
- **数据结构**:
  每一条存入向量库的记录 (Document) 必须包含以下 Metadata：
  ```json
  {
    "user_id": "unique_user_identifier",
    "timestamp": "2025-11-24T19:00:00",
    "type": "conversation_history" // 或 "preference_summary"
  }
  ```
- **检索策略**: 在调用 `VectorStore.similaritySearch` 时，强制附加 Filter 条件：`user_id == current_user_id`。

### 3.2 “对话即学习”流程 (Learning Workflow)

系统通过两个闭环来实现学习：**实时响应环** 和 **异步记忆环**。

#### A. 实时响应环 (RAG Flow)

1.  **接收指令**: 用户输入“今晚吃什么？”
2.  **记忆检索**: 系统根据 `user_id` 在向量库中检索与“饮食偏好”、“历史晚餐”相关的 Top-K 片段。
3.  **构建提示词**: 将检索到的历史偏好作为 Context 注入 Prompt。
    > System: 你是了解用户 ${userId} 的晚餐助手。根据以下记忆：[用户爱吃辣，上周吃了火锅...]，为用户推荐晚餐。
4.  **生成回复**: LLM 生成个性化推荐。

#### B. 异步记忆环 (Memory Consolidation)

为了避免向量库被无意义的闲聊充斥，需要对对话进行“提炼”。

1.  **对话分析**: 在每轮对话结束后（或积累一定轮次后），触发一个后台任务。
2.  **偏好提取**: 调用 LLM 分析最近的对话内容，提取关键信息。
    - _Input_: "今天太累了，不想吃油腻的，来点清淡的粥吧。"
    - _Extraction_: "用户状态：疲劳；偏好：清淡、粥；回避：油腻。"
3.  **向量存储**: 将提取出的**事实 (Fact)** 或 **原始高价值对话** 存入向量数据库，并打上 `user_id` 标签。

## 4. 数据模型设计

### 4.1 向量存储结构 (Vector Schema)

| 字段        | 说明                                                               |
| :---------- | :----------------------------------------------------------------- |
| `id`        | UUID                                                               |
| `content`   | 文本内容 (如：“用户不喜欢吃香菜”、“2025-11-24 晚餐吃了皮蛋瘦肉粥”) |
| `metadata`  | JSON 对象 (`user_id`, `date`, `topic`: ["food", "preference"])     |
| `embedding` | 向量数据 (1536 维或其他)                                           |

### 4.2 交互实体 (API DTO)

**请求 (ChatRequest)**

```java
public class ChatRequest {
    private String userId; // 关键字段，用于隔离
    private String message;
}
```

## 5. 接口设计 (API Design)

### 5.1 聊天接口

`POST /ai/dinner/chat`

- **功能**: 用户与助手对话，系统自动检索记忆并回复，同时异步触发记忆存储。
- **Input**: `{ "userId": "1001", "message": "我想吃点辣的" }`
- **Output**: `{ "reply": "记得你上次很喜欢那家湘菜馆，今天要不要试试..." }`

### 5.2 记忆管理接口 (可选，用于调试)

`GET /ai/dinner/memory/{userId}`

- **功能**: 查看系统记录了该用户的哪些偏好。

## 6. 关键 Prompt 设计

### 6.1 偏好提取 Prompt (用于写入向量库)

```text
你是一个记忆助理。请分析用户与AI的对话，提取用户关于饮食的偏好、习惯或禁忌。
输出简练的陈述句。
对话内容：
User: 我最近在减肥，晚上不能吃碳水。
AI: 好的，那我推荐您吃鸡胸肉沙拉。
User: 可以，但我不吃沙拉酱。

提取结果：
1. 用户正在减肥，晚餐避免碳水化合物。
2. 用户不吃沙拉酱。
```

### 6.2 推荐 Prompt (用于生成回复)

```text
你是一个贴心的晚餐助手。
基于以下关于该用户的记忆：
{{relevant_memories}}

用户当前说：{{current_message}}

请给出建议。如果记忆中有相关偏好，请务必结合。
```

## 7. 实施步骤 (Implementation Plan)

1.  **配置 PgVector**: 确保数据库支持向量存储。
2.  **实现 MemoryService**: 封装 `VectorStore`，增加 `userId` 过滤逻辑。
3.  **实现 Advisor**: 利用 Spring AI 的 Advisor 机制，在 ChatClient 中自动注入历史记忆。
4.  **开发 Controller**: 暴露聊天接口。
5.  **测试**: 模拟两个不同用户（User A 爱吃辣，User B 爱吃甜），验证推荐结果是否互不干扰且具备连续性。
