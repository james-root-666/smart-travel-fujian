package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.smarttrave.entity.ChatMessage;
import com.example.smarttrave.mapper.ChatMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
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
    private final ChatMemoryRepository chatMemoryRepository;

    public Flux<String> chatStream(Long userId, String message) {
        StringBuilder fullResponse = new StringBuilder();

        return chatService.chatStream(userId, message)
                .map(chunk -> {
                    fullResponse.append(chunk);
                    return chunk;
                })
                .doOnComplete(() -> {

                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.setUserId(userId);
                    chatMessage.setMessage(message);
                    chatMessage.setResponse(fullResponse.toString());
                    chatMessage.setCreatedAt(LocalDateTime.now());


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
        chatMemoryRepository.deleteByConversationId(String.valueOf(userId));
    }
}
