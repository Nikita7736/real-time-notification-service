package com.notifications.realtime.kafka;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {

    @Bean
    public NewTopic notificationEventsTopic() {
        return TopicBuilder.name(KafkaTopics.NOTIFICATION_EVENTS)
                .partitions(12)
                .replicas(1)
                .configs(compactionSafeRetention())
                .build();
    }

    @Bean
    public NewTopic notificationEventsDltTopic() {
        return TopicBuilder.name(KafkaTopics.NOTIFICATION_EVENTS_DLT)
                .partitions(6)
                .replicas(1)
                .build();
    }

    private Map<String, String> compactionSafeRetention() {
        Map<String, String> config = new HashMap<>();
        config.put("retention.ms", String.valueOf(3L * 24L * 60L * 60L * 1000L));
        config.put("cleanup.policy", "delete");
        return config;
    }
}
