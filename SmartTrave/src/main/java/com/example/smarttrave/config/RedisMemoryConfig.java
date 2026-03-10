package com.example.smarttrave.config;

import com.alibaba.cloud.ai.memory.redis.RedissonRedisChatMemoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisMemoryConfig {

    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private int port;

    @Bean
    public RedissonRedisChatMemoryRepository chatMemoryRepository() {
        return RedissonRedisChatMemoryRepository.builder()
                .host(host)
                .port(port)
                .build();
    }
}