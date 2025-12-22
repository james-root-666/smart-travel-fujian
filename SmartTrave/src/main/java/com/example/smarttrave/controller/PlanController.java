package com.example.smarttrave.controller;

import com.example.smarttrave.entity.TripPlan;
import com.example.smarttrave.service.AuthService;
import com.example.smarttrave.service.PlanService;
import com.example.smarttrave.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlanController {

    private final PlanService planService;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;

    @PostMapping("/trip")
    public ResponseEntity<Map<String, Object>> planTrip(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody PlanRequest request) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("未授权，请先登录");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                throw new RuntimeException("Token无效或已过期");
            }

            String username = jwtUtil.getUsernameFromToken(token);
            var user = authService.getUserByUsername(username);

            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            // 解析日期
            LocalDate startDate;
            try {
                if (request.getStartDate().contains("T")) {
                    Instant instant = Instant.parse(request.getStartDate());
                    startDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
                } else {
                    startDate = LocalDate.parse(request.getStartDate());
                }
            } catch (Exception e) {
                startDate = LocalDate.now().plusDays(1);
            }

            // 处理偏好
            String preferencesJson;
            String preferencesForAI;
            if (request.getPreferences() instanceof List) {
                List<?> prefsList = (List<?>) request.getPreferences();
                preferencesJson = objectMapper.writeValueAsString(prefsList);
                preferencesForAI = prefsList.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
            } else {
                preferencesJson = "[]";
                preferencesForAI = "";
            }

            TripPlan plan = planService.planTrip(
                    user.getId(),
                    request.getDestination(),
                    startDate,
                    request.getDays(),
                    preferencesJson,
                    preferencesForAI,
                    request.getPriceRange());

            Map<String, Object> response = new HashMap<>();
            response.put("plan", plan);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/my-plans")
    public ResponseEntity<?> getMyPlans(
            @RequestHeader("Authorization") String authHeader) {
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

            List<TripPlan> plans = planService.getUserPlans(user.getId());
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 移除旧的简化方法

    @Data
    static class PlanRequest {
        private String destination;
        private String startDate;
        private Integer days;
        private Object preferences;
        private List<Integer> priceRange;
    }
}
