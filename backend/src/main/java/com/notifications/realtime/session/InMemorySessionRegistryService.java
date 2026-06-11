package com.notifications.realtime.session;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class InMemorySessionRegistryService implements SessionRegistryService {

    private final ConcurrentHashMap<String, Set<String>> userSessions = new ConcurrentHashMap<>();

    @Override
    public void registerSession(String userId, String sessionId) {
        userSessions.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(sessionId);
    }

    @Override
    public void removeSession(String userId, String sessionId) {
        userSessions.computeIfPresent(userId, (key, sessions) -> {
            sessions.remove(sessionId);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    @Override
    public Set<String> getActiveSessions(String userId) {
        return userSessions.containsKey(userId) ? Set.copyOf(userSessions.get(userId)) : Collections.emptySet();
    }

    @Override
    public int activeConnectionCount() {
        return userSessions.values().stream().mapToInt(Set::size).sum();
    }
}
