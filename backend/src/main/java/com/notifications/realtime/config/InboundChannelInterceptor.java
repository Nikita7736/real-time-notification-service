package com.notifications.realtime.config;

import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.session.SessionRegistryService;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class InboundChannelInterceptor implements ChannelInterceptor {

    private final SessionRegistryService sessionRegistryService;
    private final GatewayMetrics gatewayMetrics;

    public InboundChannelInterceptor(SessionRegistryService sessionRegistryService, GatewayMetrics gatewayMetrics) {
        this.sessionRegistryService = sessionRegistryService;
        this.gatewayMetrics = gatewayMetrics;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // SockJS follow-up transport URLs often drop ?userId= from the browser handshake; STOMP headers survive.
            String stompUserId = accessor.getFirstNativeHeader("userId");
            if (stompUserId != null && !stompUserId.isBlank()) {
                String decoded = URLDecoder.decode(stompUserId.strip(), StandardCharsets.UTF_8);
                accessor.setUser(() -> decoded);
            }
            Principal principal = accessor.getUser();
            if (principal != null) {
                sessionRegistryService.registerSession(principal.getName(), accessor.getSessionId());
                gatewayMetrics.incrementConnects();
            }
        }

        if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            if (principal != null) {
                sessionRegistryService.removeSession(principal.getName(), accessor.getSessionId());
                gatewayMetrics.incrementDisconnects();
            }
        }

        return message;
    }
}
