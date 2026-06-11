package com.notifications.realtime.redis;

import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisPublisher {

    private final RedisTemplate<String, NotificationEventDto> redisTemplate;
    private final GatewayMetrics gatewayMetrics;

    public RedisPublisher(RedisTemplate<String, NotificationEventDto> redisTemplate, GatewayMetrics gatewayMetrics) {
        this.redisTemplate = redisTemplate;
        this.gatewayMetrics = gatewayMetrics;
    }

    public void publish(NotificationEventDto event) {
        redisTemplate.convertAndSend(RedisChannels.NOTIFICATION_FANOUT_CHANNEL, event);
        gatewayMetrics.incrementRedisPublished();
    }
}
