/**
 * 【关于工具暴露给大模型的解答】
 * 1. 这个是干嘛：利用 Spring AI 的 @Tool 注解，将后端的业务方法注册为大模型可识别和调用的“工具”（Function Calling）。
 - 总结：它们底层共享相同的 Service 层（如 articleService），但入口和出口完全不同。Controller 是给“前端页面”用的，BlogTools 是给“大模型”用的。
 * 3. 为什么需要保留：这是 AI Agent 连接真实业务系统的核心桥梁。保留它，大模型才能从单纯的“聊天机器人”升级为能执行具体业务操作的“智能助手”。
 * 4. 企业是否这么写：是的。在企业级 AI 应用（尤其是基于 Spring AI 构建的 Agent）中，将业务能力解耦并封装为 @Tool 是标准、规范且推荐的最佳实践。
 */

/**
 * 【关于 AI 工具暴露 (Function Calling) 的说明】
 * 1. 核心定位：本类专门服务于 AI 对话场景。并非所有后端接口都需要暴露给大模型，
 *    这里仅将大模型在对话中必须使用的核心业务能力（如查询文章）注册为 @Tool。
 * 2. 运行机制：在 AI 对话界面中，大模型会根据用户的提问意图，自主决定是否调用这些工具。
 *    调用后获取的实时数据会作为上下文返回给大模型，由其总结成自然语言回复给用户。
 * 3. 与 Controller 的关系（两条独立链路，互不调用）：
 *    - 传统链路 (Controller)：前端 -> Controller -> Service -> 数据库。返回 JSON 供前端渲染 UI。
 *    - AI 链路 (BlogTools)：前端 -> Chat接口 -> 大模型。大模型按需调用 @Tool -> Service -> 数据库。数据返回大模型处理。
 * 4. 为什么不全量暴露：遵循“按需暴露”原则。只暴露 AI 对话必需的方法，避免大模型上下文过载或误调用，
 *    保障系统安全与响应效率，这是企业级 AI Agent 开发的标准最佳实践。
 */
package com.wwl.myblog.tools;

import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.service.ArticleService;
import com.wwl.myblog.service.ChatService;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 博客 Agent 工具集
 * 通过 @Tool 注解将后端业务能力暴露给 LLM，让模型根据用户问题自主决定调用哪个工具
 */
@Component
public class BlogTools {
    @Resource
    private ArticleService articleService;

    @Resource
    private ChatService chatService;

    @Resource
    private SimpleVectorStore vectorStore;

    /**
     * 查询全部文章
     */
    @Tool(description = "查询博客中的全部文章列表，返回文章的 id、标题、摘要、分类、浏览量、置顶状态等信息")
    public List<Article> getAllArticles() {
        return articleService.selectAll();
    }

    /**
     * 根据 ID 查询文章详情
     */
    @Tool(description = "根据文章 ID 查询文章详情，返回包含完整正文的文章。用于总结文章、续写文章或回答与文章内容相关的问题")
    public Article getArticleById(String id) {
        return chatService.getArticleByID(id);
    }

    /**
     * 语义搜索文章（RAG 检索，阶段 3）
     * 用户问"有没有讲 XX 的文章"这类模糊主题问题时，向量库做语义相似度检索
     */
    @Tool(description = "语义搜索博客文章内容。当用户询问'有没有讲某个主题的文章'、'博客里有没有 XX 相关内容'等模糊查询时调用。参数 query 是用户关心的主题或问题，返回与查询语义最相关的文章内容片段")
    public List<String> searchArticles(String query) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build());
        return docs.stream()
                .map(Document::getText)
                .toList();
    }
} 
