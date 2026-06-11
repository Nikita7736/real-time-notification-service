package com.notifications.realtime.websocket;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

@Component
public class StompPrincipalHandshakeHandler extends DefaultHandshakeHandler {

    private static final String USER_ID_QUERY_PARAM = "userId";

    @Override
    protected Principal determineUser(
            ServerHttpRequest request,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        String query = request.getURI().getQuery();
        String userId = extractUserId(query);
        String principalName = (userId == null || userId.isBlank()) ? "guest-" + UUID.randomUUID() : userId;
        return () -> principalName;
    }

    private String extractUserId(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2 && USER_ID_QUERY_PARAM.equals(keyValue[0])) {
                return keyValue[1];
            }
        }
        return null;
    }
}
