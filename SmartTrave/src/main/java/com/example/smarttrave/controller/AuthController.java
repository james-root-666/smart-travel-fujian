package com.example.smarttrave.controller;

import com.example.smarttrave.entity.User;
import com.example.smarttrave.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        try {
            String token = authService.register(request.getUsername(), request.getPassword(), request.getEmail());
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("message", "注册成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        try {
            String token = authService.login(request.getUsername(), request.getPassword());
            User user = authService.getUserByUsername(request.getUsername());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @Data
    static class RegisterRequest {
        private String username;
        private String password;
        private String email;
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody UpdateProfileRequest request,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // 从 Authorization header 获取 token
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("未授权");
            }
            String token = authHeader.substring(7);

            // 从 token 获取用户名，然后获取用户
            String username = authService.getUsernameFromToken(token);
            User currentUser = authService.getUserByUsername(username);
            if (currentUser == null) {
                throw new RuntimeException("用户不存在");
            }

            // 更新用户资料
            User updatedUser = authService.updateProfile(
                    currentUser.getId(),
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "资料更新成功");
            response.put("user", Map.of(
                    "id", updatedUser.getId(),
                    "username", updatedUser.getUsername(),
                    "email", updatedUser.getEmail()));
            // 如果密码改变，需要通知前端重新登录
            response.put("passwordChanged", request.getPassword() != null && !request.getPassword().isEmpty());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @Data
    static class UpdateProfileRequest {
        private String username;
        private String email;
        private String password;
    }
}
