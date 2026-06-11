package com.notifications.realtime.subscription;

import java.util.Set;

public interface SubscriptionRegistryService {
    void subscribe(String userId, String topicKey);
    void unsubscribe(String userId, String topicKey);
    Set<String> subscribers(String topicKey);
}
