package com.example.smarttrave.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * ChatService - 封装 ChatClient 的调用逻辑
 * 提供同步和流式聊天接口
 */
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;

    /**
     * 流式聊天 - 返回响应流
     *
     * @param conversationId 会话ID（用于区分不同的对话上下文）
     * @param message        用户消息
     * @return 响应流
     */
    public Flux<String> chatStream(Object conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param("conversationId", String.valueOf(conversationId)))
                .stream()
                .content();
    }

    /**
     * 同步聊天 - 返回完整响应
     *
     * @param conversationId 会话ID
     * @param message        用户消息
     * @return 完整响应文本
     */
    public String chat(Object conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param("conversationId", String.valueOf(conversationId)))
                .call()
                .content();
    }
}
