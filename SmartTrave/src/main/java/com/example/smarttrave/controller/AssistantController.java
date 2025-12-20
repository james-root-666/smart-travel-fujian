package com.example.smarttrave.controller;

import com.example.smarttrave.entity.ChatMessage;
import com.example.smarttrave.service.AssistantService;
import com.example.smarttrave.service.AuthService;
import com.example.smarttrave.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AssistantController {
    
    private final AssistantService assistantService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    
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
    
    @Data
    static class ChatRequest {
        private String message;
    }
}

