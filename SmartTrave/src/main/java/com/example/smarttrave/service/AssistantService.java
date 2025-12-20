package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.smarttrave.entity.ChatMessage;
import com.example.smarttrave.mapper.ChatMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssistantService {
    
    private final ChatMessageMapper chatMessageMapper;
    private final AiService aiService;
    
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
                .last("LIMIT 50")
        );
    }
}

