package com.example.smarttrave.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {
    
    @Value("${ai.api.key}")
    private String apiKey;
    
    @Value("${ai.api.url}")
    private String apiUrl;
    
    @Value("${ai.api.model}")
    private String model;
    
    private WebClient webClient;
    private final ObjectMapper objectMapper;
    
    public AiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
    
    public String generateResponse(String prompt) {
        try {
            // 构建请求体，根据阿里云 DashScope API 文档格式
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            // 构建 messages 数组
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", new Object[]{userMessage});
            requestBody.put("input", input);
            
            // 构建 parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("temperature", 0.7);
            parameters.put("max_tokens", 2000);
            requestBody.put("parameters", parameters);
            
            // 发送请求，阿里云 DashScope 使用 Authorization: Bearer <api_key> 或 X-DashScope-API-Key: <api_key>
            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("X-DashScope-API-Key", apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse -> {
                        return clientResponse.bodyToMono(String.class)
                                .flatMap(body -> {
                                    System.err.println("API Error Response: " + body);
                                    return Mono.error(new RuntimeException("API调用失败: " + clientResponse.statusCode() + " - " + body));
                                });
                    })
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(60))
                    .block();
            
            if (response != null) {
                System.out.println("API Response: " + response);
                JsonNode jsonNode = objectMapper.readTree(response);
                
                // 检查是否有 output 字段
                if (jsonNode.has("output")) {
                    JsonNode output = jsonNode.path("output");
                    if (output.has("choices") && output.path("choices").isArray()) {
                        JsonNode choices = output.path("choices");
                        if (choices.size() > 0) {
                            JsonNode firstChoice = choices.get(0);
                            if (firstChoice.has("message")) {
                                JsonNode message = firstChoice.path("message");
                                if (message.has("content")) {
                                    return message.path("content").asText();
                                }
                            }
                        }
                    }
                }
                
                // 如果格式不对，尝试直接返回 response
                return "抱歉，AI服务返回格式异常，请稍后再试。";
            }
            return "抱歉，AI服务暂时无法响应，请稍后再试。";
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("401")) {
                return "AI服务认证失败，请检查API密钥配置。";
            }
            return "AI服务调用失败：" + (errorMsg != null ? errorMsg : e.getClass().getSimpleName());
        }
    }
}

