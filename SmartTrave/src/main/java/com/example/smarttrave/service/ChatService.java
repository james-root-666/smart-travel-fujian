package com.example.smarttrave.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.MemoryId;
import reactor.core.publisher.Flux;

@AiService(streamingChatModel = "openAiStreamingChatModel", chatMemoryProvider = "chatMemoryProvider")
public interface ChatService {

    @SystemMessage("你是一个专业的福建旅游助手。请回答关于福建旅游的问题，包括景点推荐、行程规划、美食推荐等。回答要专业、友好、详细。")
    String chat(@MemoryId Object memoryId, @UserMessage String message);

    @SystemMessage("你是一个专业的福建旅游助手。请回答关于福建旅游的问题，包括景点推荐、行程规划、美食推荐等。回答要专业、友好、详细。")
    Flux<String> chatStream(@MemoryId Object memoryId, @UserMessage String message);
}
