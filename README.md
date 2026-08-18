# MyBlog - AI Agent 个人博客系统

基于 Spring Boot + Spring AI 的个人博客系统，集成了 AI Agent 能力：**工具调用（Tool Calling）**、**多轮对话记忆（ChatMemory）**、**语义检索增强生成（RAG）**。

## 功能特性

### 基础模块

| 模块 | 功能 | 说明 |
|---|---|---|
| 用户 | 注册、登录、注销 | BCrypt 加密存储，Session 会话管理 |
| 文章 | 查询、发布、修改、删除 | 写操作需管理员权限 |
| 权限 | 拦截器白名单鉴权 | 未登录返回 401，非管理员返回 403 JSON |

### AI Agent 能力

| 能力 | 实现 | 说明 |
|---|---|---|
| Tool Calling | `BlogTools` + `@Tool` 注解 | LLM 自主决策调用工具（查文章列表、详情、语义搜索） |
| ChatMemory | `MessageWindowChatMemory` | 滑动窗口记忆（10 条），按浏览器 Session 隔离会话 |
| RAG | `TokenTextSplitter` + `SimpleVectorStore` | 启动时离线索引文章，提问时语义检索 Top-K 片段 |

### Agent 工作流

```
启动时（离线索引）：
MySQL 文章 → 切块(TokenTextSplitter) → 向量化(BAAI/bge-m3) → 内存向量库

提问时（在线推理）：
用户提问 → DeepSeek 决策 → 调 @Tool 工具
                            ├── getArticleById（精确查询）
                            ├── getAllArticles（列表查询）
                            └── searchArticles（语义模糊检索，走向量库）
                            → 结合对话记忆(ChatMemory) → 流式回答
```

## 技术栈

### 后端

- **Java 17** + **Spring Boot 4.1.0**
- **Spring AI 2.0.0**（DeepSeek ChatModel + OpenAI 兼容 Embedding 客户端）
- **MyBatis-Plus 3.5.17** + MySQL
- **DeepSeek**（对话模型）+ **硅基流动 BAAI/bge-m3**（Embedding 模型）

### 前端

- **Vue 3** + Vite + Vue Router + Axios
- 页面：首页、文章详情、AI 对话、登录、写文章

## 项目结构

```
MyBlog/
├── src/main/java/com/wwl/myblog/
│   ├── controller/          # REST 接口（用户/文章/AI 对话）
│   ├── configuration/       # 拦截器、向量库、索引初始化器
│   ├── tools/BlogTools.java # AI 工具集（@Tool 方法）
│   ├── service/             # 业务逻辑层
│   ├── mapper/              # MyBatis-Plus 数据访问层
│   └── Prompt/              # 系统提示词常量
├── frontend/                # Vue 3 前端项目
├── openapi.json             # API 接口文档（Apifox 导出）
└── .qoder/skills/           # Qoder Agent 技能（项目启动手册）
```

## 快速开始

### 1. 环境变量（IDEA 运行配置）

| 变量 | 说明 |
|---|---|
| `DB_USERNAME` | MySQL 用户名 |
| `DB_PASSWORD` | MySQL 密码 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key（对话模型） |
| `EMBEDDING_API_KEY` | 硅基流动 API Key（向量化） |

> 修改环境变量后需完全重启 IDEA 生效。

### 2. 启动后端

```bash
# 检查 8080 端口无残留进程
netstat -ano | findstr :8080

# IDEA 运行 MyBlogApplication
```

启动成功标志：控制台出现 `[RAG] 索引构建完成：文章 4 篇，切块 N 个`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 4. 测试 AI 对话

```json
POST /wwl/ai/chat
{"message": "博客里有没有讲 MySQL 的文章？"}
```

预期：模型调用 `searchArticles` 工具，返回《MySQL索引优化实战》相关内容。

## 核心接口

| 接口 | 方法 | 说明 |
|---|---|---|
| `/wwl/user/login` | POST | 登录 |
| `/wwl/user/register` | POST | 注册 |
| `/wwl/ai/chat` | POST | AI 对话（流式返回，支持工具调用） |
| `/wwl/article/**` | GET/POST/PUT/DELETE | 文章 CRUD（写操作需管理员） |
