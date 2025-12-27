package com.example.smarttrave.controller;

import com.example.smarttrave.entity.ChatMessage;
import com.example.smarttrave.service.AssistantService;
import com.example.smarttrave.service.AuthService;
import com.example.smarttrave.service.SiteStatisticsService;
import com.example.smarttrave.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.codec.ServerSentEvent;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class AssistantController {

    private final AssistantService assistantService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final SiteStatisticsService statisticsService;

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChatRequest request) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Flux.just("error:未授权，请先登录");
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return Flux.just("error:Token无效或已过期");
        }

        String username = jwtUtil.getUsernameFromToken(token);
        var user = authService.getUserByUsername(username);

        if (user == null) {
            return Flux.just("error:用户不存在");
        }

        // 增加AI咨询统计计数
        statisticsService.incrementAiConsultations();

        return assistantService.chatStream(user.getId(), request.getMessage())
                .onErrorResume(e -> Flux.just("error:" + e.getMessage()));
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChatRequest request) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "未授权，请先登录");
                return ResponseEntity.status(401).body(response);
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "Token无效或已过期");
                return ResponseEntity.status(401).body(response);
            }

            String username = jwtUtil.getUsernameFromToken(token);
            var user = authService.getUserByUsername(username);

            if (user == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            ChatMessage chatMessage = assistantService.chat(user.getId(), request.getMessage());

            Map<String, Object> response = new HashMap<>();
            response.put("response", chatMessage.getResponse());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "未授权，请先登录");
                return ResponseEntity.status(401).body(response);
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "Token无效或已过期");
                return ResponseEntity.status(401).body(response);
            }

            String username = jwtUtil.getUsernameFromToken(token);
            var user = authService.getUserByUsername(username);

            if (user == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }

            List<ChatMessage> history = assistantService.getChatHistory(user.getId());
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/history")
    public ResponseEntity<?> clearHistory(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("error", "未授权，请先登录"));
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).body(Map.of("error", "Token无效或已过期"));
            }

            String username = jwtUtil.getUsernameFromToken(token);
            var user = authService.getUserByUsername(username);

            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("error", "用户不存在"));
            }

            // 清除 AI 上下文记忆
            assistantService.clearMemory(user.getId());

            return ResponseEntity.ok(Map.of("message", "聊天记忆已清除"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @Data
    static class ChatRequest {
        private String message;
    }
}
