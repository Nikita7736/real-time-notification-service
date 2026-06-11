package com.notifications.realtime.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisPubSubConfig {

    /**
     * Default {@link org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer} uses an
     * ObjectMapper that does not reliably round-trip {@link java.time.Instant}, which breaks pub/sub decode
     * and prevents WebSocket delivery after Kafka consume.
     */
    @Bean
    public Jackson2JsonRedisSerializer<NotificationEventDto> notificationEventDtoRedisSerializer() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonRedisSerializer<>(mapper, NotificationEventDto.class);
    }

    @Bean
    public RedisTemplate<String, NotificationEventDto> redisTemplate(
            RedisConnectionFactory connectionFactory,
            Jackson2JsonRedisSerializer<NotificationEventDto> notificationEventDtoRedisSerializer
    ) {
        RedisTemplate<String, NotificationEventDto> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(notificationEventDtoRedisSerializer);
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashValueSerializer(notificationEventDtoRedisSerializer);
        redisTemplate.setDefaultSerializer(notificationEventDtoRedisSerializer);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter notificationEventListenerAdapter
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(notificationEventListenerAdapter, new PatternTopic(RedisChannels.NOTIFICATION_FANOUT_CHANNEL));
        return container;
    }

    @Bean
    public MessageListenerAdapter notificationEventListenerAdapter(
            NotificationRedisSubscriber subscriber,
            Jackson2JsonRedisSerializer<NotificationEventDto> notificationEventDtoRedisSerializer
    ) {
        MessageListenerAdapter adapter = new MessageListenerAdapter(subscriber, "onMessage");
        adapter.setSerializer(notificationEventDtoRedisSerializer);
        return adapter;
    }
}
