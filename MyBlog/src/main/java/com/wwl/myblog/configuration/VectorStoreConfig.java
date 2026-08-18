package com.wwl.myblog.configuration;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RAG 向量化配置（阶段 3）
 * 硅基流动 Embedding（OpenAI 兼容协议）+ 内存版向量库
 */
@Configuration
public class VectorStoreConfig {

    /**
     * EmbeddingModel：把文本转成向量
     * 硅基流动是 OpenAI 兼容协议，直接用 OpenAiEmbeddingModel 指向其接口
     * 注意：不用 spring-ai-starter-model-openai（会与 DeepSeek 聊天模型自动配置冲突），手动装配
     */
    @Bean
    public EmbeddingModel embeddingModel(
            @Value("${spring.ai.embedding.siliconflow.api-key}") String apiKey,
            @Value("${spring.ai.embedding.siliconflow.base-url}") String baseUrl,
            @Value("${spring.ai.embedding.siliconflow.model}") String model) {

        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .model(model)
                .build();

        // 未显式传 OpenAIClient 时，构造器会根据 options 自动构建客户端
        return OpenAiEmbeddingModel.builder()
                .options(options)
                .build();
    }

    /**
     * SimpleVectorStore：内存版向量库（零部署，重启后由索引初始化器重建）
     */
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
