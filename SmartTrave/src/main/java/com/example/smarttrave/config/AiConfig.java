package com.example.smarttrave.config;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * AI 配置类
 * 配置 ChatClient，集成：
 * 1. DashScope 聊天模型（阿里云通义千问）
 * 2. Redis 向量存储（RAG 检索增强生成）
 * 3. Redis 聊天记忆（会话上下文管理）
 * 4. MCP 工具调用（百度地图等外部工具）
 */
@Slf4j
@Configuration
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class AiConfig {

    private final RedisVectorStore vectorStore;

    @Value("classpath:/prompttemplate/prompt.md")
    private Resource promptResource;

    @Value("${ai.chat.memory.max-messages:20}")
    private int maxMessages;

    @Value("${ai.rag.top-k:10}")
    private int ragTopK;

    @Value("${ai.rag.similarity-threshold:0.3}")
    private double ragSimilarityThreshold;

    /**
     * 配置 ChatClient Bean
     * 集成聊天记忆、RAG 检索、工具调用等功能
     */
    @Bean("chatClient")
    public ChatClient chatClient(
            DashScopeChatModel dashScopeChatModel,
            ChatMemoryRepository chatMemoryRepository,
            ToolCallbackProvider[] toolCallbackProviders) throws IOException {

        log.info("初始化 ChatClient，配置参数：maxMessages={}, ragTopK={}, ragSimilarityThreshold={}",
                maxMessages, ragTopK, ragSimilarityThreshold);

        // 配置聊天记忆窗口
        MessageWindowChatMemory windowChatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(maxMessages)
                .build();

        // 读取系统提示词
        String systemPrompt = promptResource.getContentAsString(StandardCharsets.UTF_8);
        log.info("系统提示词加载成功，长度：{} 字符", systemPrompt.length());

        // 构建 ChatClient
        ChatClient.Builder builder = ChatClient
                .builder(dashScopeChatModel)
                .defaultOptions(DashScopeChatOptions.builder()
                        .enableThinking(true)
                        .withMultiModel(true)
                        .build())
                .defaultSystem(systemPrompt)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(windowChatMemory).build());

        // 注册所有工具回调
        if (toolCallbackProviders != null && toolCallbackProviders.length > 0) {
            log.info("注册 {} 个工具回调提供者", toolCallbackProviders.length);
            builder.defaultToolCallbacks(toolCallbackProviders);
        }

        return builder.build();
    }
}