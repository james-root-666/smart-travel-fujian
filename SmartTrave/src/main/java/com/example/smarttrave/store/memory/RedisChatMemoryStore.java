package com.example.smarttrave.store.memory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisChatMemoryStore implements ChatMemoryStore {

    private final StringRedisTemplate redisTemplate;

    // Key prefix for chat memory
    private static final String KEY_PREFIX = "chat:memory:";

    // Default TTL for chat memory (e.g., 7 days)
    private static final long TTL_DAYS = 7;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String key = KEY_PREFIX + memoryId;
        List<String> jsonMessages = redisTemplate.opsForList().range(key, 0, -1);

        if (jsonMessages == null || jsonMessages.isEmpty()) {
            return new ArrayList<>();
        }

        return jsonMessages.stream()
                .map(json -> {
                    try {
                        return ChatMessageDeserializer.messageFromJson(json);
                    } catch (Exception e) {
                        log.error("Failed to deserialize message", e);
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String key = KEY_PREFIX + memoryId;

        // Clear existing list and push new messages
        // Note: For production, consider using a transaction or Lua script for
        // atomicity if needed.
        // But for simple chat memory, replacing the list is often acceptable usage
        // pattern
        // if we are just appending or if the list is small.
        // However, ChatMemory usually provides the FULL list of messages to
        // 'updateMessages',
        // so we should overwrite the list.

        redisTemplate.delete(key);

        if (messages == null || messages.isEmpty()) {
            return;
        }

        List<String> jsonMessages = messages.stream()
                .map(ChatMessageSerializer::messageToJson)
                .collect(Collectors.toList());

        redisTemplate.opsForList().rightPushAll(key, jsonMessages);
        redisTemplate.expire(key, TTL_DAYS, TimeUnit.DAYS);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        String key = KEY_PREFIX + memoryId;
        redisTemplate.delete(key);
    }
}
