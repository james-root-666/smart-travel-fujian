package com.example.smarttrave.config;

import com.alibaba.cloud.ai.memory.redis.RedissonRedisChatMemoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.time.Duration;
import java.util.List;

/**
 * 带 TTL 过期时间的 Redis 聊天记忆仓库（装饰器模式）
 * <p>
 * 基于 {@link RedissonRedisChatMemoryRepository} 实现序列化/反序列化，
 * 在其基础上增加 TTL 过期和自动刷新功能。
 * <p>
 * 序列化方式与 RedissonRedisChatMemoryRepository 完全一致（Jackson JSON），
 * 每次读写操作自动刷新 TTL，超过过期时间未使用的对话会自动被 Redis 清除。
 */
@Slf4j
public class TtlRedisChatMemoryRepository implements ChatMemoryRepository {

    /**
     * 与 RedissonRedisChatMemoryRepository 内部使用的默认 key 前缀保持一致
     */
    private static final String KEY_PREFIX = "spring_ai_alibaba_chat_memory:";

    private final RedissonRedisChatMemoryRepository delegate;
    private final RedissonClient redissonClient;
    private final Duration ttl;

    /**
     * @param delegate       官方 RedissonRedisChatMemoryRepository 实例（负责序列化/反序列化）
     * @param redissonClient Redisson 客户端（用于 TTL 操作和存在性检查）
     * @param ttl            对话记忆的过期时间
     */
    public TtlRedisChatMemoryRepository(RedissonRedisChatMemoryRepository delegate,
                                        RedissonClient redissonClient,
                                        Duration ttl) {
        this.delegate = delegate;
        this.redissonClient = redissonClient;
        this.ttl = ttl;
    }

    @Override
    public List<String> findConversationIds() {
        return delegate.findConversationIds();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        List<Message> messages = delegate.findByConversationId(conversationId);
        if (!messages.isEmpty()) {
            // 读取时刷新 TTL（活跃对话续期）
            refreshTtl(conversationId);
        }
        return messages;
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        delegate.saveAll(conversationId, messages);
        // 保存后设置 TTL 过期时间
        refreshTtl(conversationId);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        delegate.deleteByConversationId(conversationId);
    }

    /**
     * 检查对话记忆是否存在于 Redis 中
     */
    public boolean existsConversation(String conversationId) {
        String key = KEY_PREFIX + conversationId;
        RList<String> rList = redissonClient.getList(key);
        return rList.isExists();
    }

    /**
     * 刷新指定对话的 TTL 过期时间
     */
    private void refreshTtl(String conversationId) {
        try {
            String key = KEY_PREFIX + conversationId;
            RList<String> rList = redissonClient.getList(key);
            rList.expire(ttl);
        } catch (Exception e) {
            log.warn("刷新对话 TTL 失败, conversationId: {}", conversationId, e);
        }
    }
}
