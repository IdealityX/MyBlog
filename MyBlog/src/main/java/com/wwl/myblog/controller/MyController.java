package com.wwl.myblog.controller;

import com.wwl.myblog.Prompt.PromptConstant;
import com.wwl.myblog.pojo.AIChat.ChatRequest;
import com.wwl.myblog.pojo.AIContinue.ContinueRequest;
import com.wwl.myblog.pojo.article.Article;
import com.wwl.myblog.service.ChatService;
import com.wwl.myblog.tools.BlogTools;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/wwl/ai")
class MyController {

    private final ChatClient chatClient;

    @Resource
    private ChatService chatService;

    @Resource
    private BlogTools blogTools;


    // 【解答你的疑问】为什么使用有参构造函数？
    // 1. Spring 最佳实践：Spring 官方强烈推荐使用构造器注入（而非 @Resource/@Autowired 字段注入），以确保 final 字段的不可变性和线程安全。
    // 2. Spring AI 官方示例：在 Spring AI 官方文档的 Controller 示例中，正是通过注入 ChatClient.Builder 并在构造函数中调用 build() 来初始化 ChatClient 的。
    // 3. 当前代码结构：类中的 chatClient 被声明为 private final，因此必须通过构造函数进行初始化赋值。
    // 补充：如果你不想使用有参构造，需要去掉 chatClient 的 final 修饰符，改用 @Resource 注入 Builder，并配合 @PostConstruct 注解进行初始化，但这违背了 Spring 的推荐规范。
    public MyController(ChatClient.Builder chatClientBuilder) {
        // 对话记忆：必须在构造时创建一次、跨请求共享
         // 若每次请求都 new 一个，历史消息永远是空的
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(10)
                .build();

        this.chatClient = chatClientBuilder
                // 注册记忆 Advisor：每次请求自动携带历史消息，并在本轮结束后写入新消息
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    //AI总结
    @GetMapping("/summary/{id}")
    Flux<String> generation(@PathVariable String id) {
        //现在数据库中查询当前文档的内容
        Article articleByID = chatService.getArticleByID(id);

        // 构建动态用户提示词（系统提示词由 PromptConstant 统一管理）
        String userPrompt = PromptConstant.SUMMARY_USER_TEMPLATE.formatted(articleByID.getContent());

        return chatClient.prompt()
                .system(PromptConstant.SUMMARY_SYSTEM_PROMPT)
                .user(userPrompt)
                .stream()
                .content();
    }

    //AI续写
    @PostMapping("/continue")
    Flux<String> continuePrompt(@RequestBody ContinueRequest continueRequest) {

        // 构建动态用户提示词（系统提示词由 PromptConstant 统一管理）
        String userPrompt = PromptConstant.CONTINUE_USER_TEMPLATE.formatted(continueRequest.getContent());

        return chatClient.prompt()
                .system(PromptConstant.CONTINUE_SYSTEM_PROMPT)
                .user(userPrompt)
                .stream()
                .content();
    }

    /**
     * AI 通用对话（Agent 模式）
     * LLM 根据用户自然语言自主决定是否调用工具（查询文章列表/详情）
     * 通过 session.getId() 作为 conversationId，实现每个浏览器会话独立的对话记忆
     */
    @PostMapping("/chat")
    Flux<String> chat(@RequestBody ChatRequest chatRequest, HttpSession session) {

        return chatClient.prompt()
                // Spring AI 2.0 要求显式提供 conversationId，否则记忆 Advisor 会报错
                .advisors(advisorSpec -> {
                    // 1. 传递参数：为记忆 Advisor 指定 conversationId，实现不同会话的记忆隔离
                    advisorSpec.param(ChatMemory.CONVERSATION_ID, session.getId());
                    
                    // 2. 环境增强 (Advisor) 的其他操作示例：
                    // 可以动态添加当前请求专属的自定义 Advisor（例如：日志拦截、RAG知识检索、安全过滤等）
                    // advisorSpec.advisors(new MyCustomRequestResponseAdvisor());
                    
                    // 可以传递其他自定义业务参数，供下游 Advisor 链或 Prompt 模板使用
                    // advisorSpec.param("userId", session.getAttribute("userId"));
                })
                .system(PromptConstant.AGENT_SYSTEM_PROMPT)
                .tools(blogTools)
                .user(chatRequest.getMessage())
                .stream()
                .content();
    }
}
