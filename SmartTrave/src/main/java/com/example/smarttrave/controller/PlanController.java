package com.example.smarttrave.controller;

import com.example.smarttrave.entity.TripPlan;
import com.example.smarttrave.service.AuthService;
import com.example.smarttrave.service.PlanService;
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
    
    @PostMapping("/trip")
    public ResponseEntity<Map<String, Object>> planTrip(
            @RequestHeader("Authorization") String token,
            @RequestBody PlanRequest request) {
        try {
            String username = extractUsernameFromToken(token);
            var user = authService.getUserByUsername(username);
            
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
                preferencesForAI
            );
            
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
    public ResponseEntity<List<TripPlan>> getMyPlans(
            @RequestHeader("Authorization") String token) {
        String username = extractUsernameFromToken(token);
        var user = authService.getUserByUsername(username);
        List<TripPlan> plans = planService.getUserPlans(user.getId());
        return ResponseEntity.ok(plans);
    }
    
    private String extractUsernameFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return token; // 简化处理，实际应该使用JwtUtil
    }
    
    @Data
    static class PlanRequest {
        private String destination;
        private String startDate;
        private Integer days;
        private Object preferences;
    }
}

