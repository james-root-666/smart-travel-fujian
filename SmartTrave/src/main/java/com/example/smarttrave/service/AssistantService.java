package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.smarttrave.entity.ChatMessage;
import com.example.smarttrave.mapper.ChatMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssistantService {

    private final ChatMessageMapper chatMessageMapper;
    private final AiService aiService;

    public Flux<String> chatStream(Long userId, String message) {
        String prompt = "你是一个专业的福建旅游助手。请回答关于福建旅游的问题，包括景点推荐、行程规划、美食推荐等。回答要专业、友好、详细。用户问题：" + message;

        StringBuilder fullResponse = new StringBuilder();

        return aiService.generateStreamResponse(prompt)
                .map(chunk -> {
                    fullResponse.append(chunk);
                    return chunk;
                })
                .doOnComplete(() -> {
                    // 在流结束时保存到数据库
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.setUserId(userId);
                    chatMessage.setMessage(message);
                    chatMessage.setResponse(fullResponse.toString());
                    chatMessage.setCreatedAt(LocalDateTime.now());

                    // 使用 boundedElastic 调度器执行阻塞的数据库操作
                    Mono.fromRunnable(() -> chatMessageMapper.insert(chatMessage))
                            .subscribeOn(Schedulers.boundedElastic())
                            .subscribe();
                });
    }

    public ChatMessage chat(Long userId, String message) {
        String prompt = "你是一个专业的福建旅游助手。请回答关于福建旅游的问题，包括景点推荐、行程规划、美食推荐等。回答要专业、友好、详细。用户问题：" + message;

        String response = aiService.generateResponse(prompt);

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setUserId(userId);
        chatMessage.setMessage(message);
        chatMessage.setResponse(response);
        chatMessage.setCreatedAt(LocalDateTime.now());

        chatMessageMapper.insert(chatMessage);
        return chatMessage;
    }

    public List<ChatMessage> getChatHistory(Long userId) {
        return chatMessageMapper.selectList(
                Wrappers.lambdaQuery(ChatMessage.class)
                        .eq(ChatMessage::getUserId, userId)
                        .orderByDesc(ChatMessage::getCreatedAt)
                        .last("LIMIT 50"));
    }
}
