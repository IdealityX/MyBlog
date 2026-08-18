---
name: myblog-startup
description: 启动 MyBlog 个人博客项目（Spring Boot + Spring AI 2.0 + DeepSeek + MySQL），执行环境变量检查、8080 端口清理、启动验证与接口测试。当用户说"启动项目""运行 MyBlog""起服务"等时使用。
---

# MyBlog 启动手册

## 前置条件（每次启动前检查）

### 1. 环境变量

项目需要 4 个环境变量，全部配置在 IDEA Run/Debug Configurations 的 Environment variables 中：

| 变量 | 用途 |
|---|---|
| `DB_USERNAME` | MySQL 用户名 |
| `DB_PASSWORD` | MySQL 密码 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key（对话模型） |
| `EMBEDDING_API_KEY` | 硅基流动 API Key（RAG 向量化） |

**注意**：修改环境变量后必须完全重启 IDEA（仅重新运行不生效，环境变量从父进程继承）。

### 2. 端口检查

项目监听 8080 端口，启动前检查是否有残留进程：

```powershell
netstat -ano | findstr :8080
```

若有 PID 输出，说明有残留实例占用，需先结束该进程再启动。

## 启动验证

启动成功后，控制台日志必须出现：

```
[RAG] 索引构建完成：文章 4 篇，切块 N 个
```

该日志证明：MySQL 连接成功 + 硅基流动 Embedding 正常 + 向量库构建完成。若未出现，优先检查环境变量是否已重启 IDEA 生效。

## 验收测试

用 Apifox 或 curl 测试 AI 对话接口：

```
POST /wwl/ai/chat
{"message": "博客里有没有讲 MySQL 的文章？"}
```

预期：返回《MySQL索引优化实战》相关内容，证明 Tool Calling + RAG 链路正常。
