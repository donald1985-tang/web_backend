package com.example.web_backend.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置类
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        
        // 设置键序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        // 设置值序列化器
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        // 设置哈希键序列化器
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        // 设置哈希值序列化器
        redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        redisTemplate.afterPropertiesSet();
        
        // 测试Redis连接
        try {
            redisTemplate.getConnectionFactory().getConnection().ping();
            System.out.println("✅ Redis连接测试成功!");
        } catch (Exception e) {
            System.err.println("❌ Redis连接测试失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return redisTemplate;
    }
}
