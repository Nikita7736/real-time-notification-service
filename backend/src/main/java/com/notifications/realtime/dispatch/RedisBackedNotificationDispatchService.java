package com.notifications.realtime.dispatch;

import com.notifications.realtime.notification.dto.NotificationEventDto;
import com.notifications.realtime.redis.RedisPublisher;
import org.springframework.stereotype.Service;

@Service
public class RedisBackedNotificationDispatchService implements NotificationDispatchService {

    private final RedisPublisher redisPublisher;

    public RedisBackedNotificationDispatchService(RedisPublisher redisPublisher) {
        this.redisPublisher = redisPublisher;
    }

    @Override
    public void dispatch(NotificationEventDto event) {
        redisPublisher.publish(event);
    }
}
