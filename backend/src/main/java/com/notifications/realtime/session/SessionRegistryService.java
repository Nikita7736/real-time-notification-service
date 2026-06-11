package com.notifications.realtime.session;

import java.util.Set;

public interface SessionRegistryService {
    void registerSession(String userId, String sessionId);
    void removeSession(String userId, String sessionId);
    Set<String> getActiveSessions(String userId);
    int activeConnectionCount();
}
