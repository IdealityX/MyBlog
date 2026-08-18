package com.wwl.myblog.configuration;

import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.service.ArticleService;
import jakarta.annotation.Resource;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * RAG 索引初始化器（阶段 3）
 * 应用启动时：查全部文章 → 切块 → 向量化 → 写入向量库（离线索引，只做一次）
 */
@Component
public class ArticleIndexInitializer implements CommandLineRunner {

    @Resource
    private ArticleService articleService;

    @Resource
    private SimpleVectorStore vectorStore;

    
    @Override
    public void run(String @NonNull ... args) {
        List<Article> articles = articleService.selectAll();
        if (articles.isEmpty()) {
            return;
        }

        // 切块器：目标 800 token/块，最小 350 字符防碎片，短于 5 的块不嵌入
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(5)
                .build();

        List<Document> documents = new ArrayList<>();
        for (Article article : articles) {
            // 元数据记录文章 ID 和标题：检索命中后可溯源到原文
            Document document = new Document(article.getContent(), Map.of(
                    "articleId", article.getId(),
                    "title", article.getTitle()));

            // splitter.apply 执行切块，每块继承原文档的元数据(为什么要这么写？)
            documents.addAll(splitter.apply(List.of(document)));
        }

        // 批量向量化并写入内存向量库
        vectorStore.add(documents);

        System.out.println("[RAG] 索引构建完成：文章 " + articles.size() + " 篇，切块 " + documents.size() + " 个");
    }
}
