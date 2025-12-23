package com.example.smarttrave.service;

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
    private final ChatService chatService;
    private final dev.langchain4j.store.memory.chat.ChatMemoryStore chatMemoryStore;

    public Flux<String> chatStream(Long userId, String message) {
        StringBuilder fullResponse = new StringBuilder();

        return chatService.chatStream(userId, message)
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
        String response = chatService.chat(userId, message);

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

    public void clearMemory(Long userId) {
        chatMemoryStore.deleteMessages(userId);
    }
}
