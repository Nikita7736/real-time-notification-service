package com.notifications.realtime.subscription;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class InMemorySubscriptionRegistryService implements SubscriptionRegistryService {

    private final ConcurrentHashMap<String, Set<String>> topicSubscribers = new ConcurrentHashMap<>();

    @Override
    public void subscribe(String userId, String topicKey) {
        topicSubscribers.computeIfAbsent(topicKey, key -> ConcurrentHashMap.newKeySet()).add(userId);
    }

    @Override
    public void unsubscribe(String userId, String topicKey) {
        topicSubscribers.computeIfPresent(topicKey, (key, subscribers) -> {
            subscribers.remove(userId);
            return subscribers.isEmpty() ? null : subscribers;
        });
    }

    @Override
    public Set<String> subscribers(String topicKey) {
        return topicSubscribers.containsKey(topicKey)
                ? Set.copyOf(topicSubscribers.get(topicKey))
                : Collections.emptySet();
    }
}
