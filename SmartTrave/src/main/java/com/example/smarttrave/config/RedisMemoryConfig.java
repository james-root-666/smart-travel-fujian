package com.example.smarttrave.config;

import com.alibaba.cloud.ai.memory.redis.RedissonRedisChatMemoryRepository;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Redis 聊天记忆配置
 * 使用带 TTL（过期时间）的 ChatMemoryRepository，防止 Redis 内存无限增长
 * 序列化方式基于 RedissonRedisChatMemoryRepository（Jackson JSON）
 */
@Configuration
public class RedisMemoryConfig {

    @Value("${spring.data.redis.port}")
    private Integer port;
    @Value("${spring.data.redis.host}")
    private String host;
//    @Value("${spring.data.redis.password}")
//    private String password;

    /**
     * 对话记忆在 Redis 中的过期时间（默认 2 小时）
     * 过期后 AI 会从数据库重新加载历史消息到 Redis
     */
    @Value("${ai.chat.memory.ttl-hours:2}")
    private int ttlHours;

    @Bean
    public RedissonClient chatRedissonClient() {
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://" + host + ":" + port);
//                .setPassword(password);
        return Redisson.create(config);
    }

    @Bean
    public ChatMemoryRepository chatMemoryRepository(RedissonClient chatRedissonClient) {
        // 使用官方 RedissonRedisChatMemoryRepository 的 builder 创建实例
        RedissonRedisChatMemoryRepository delegate = RedissonRedisChatMemoryRepository.builder()
                .host(host)
                .port(port)
//                .password(password)
                .build();

        // 用 TTL 装饰器包装，增加过期和自动刷新功能
        return new TtlRedisChatMemoryRepository(delegate, chatRedissonClient, Duration.ofHours(ttlHours));
    }
}
