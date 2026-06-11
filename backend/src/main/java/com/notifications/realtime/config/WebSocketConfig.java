package com.notifications.realtime.config;

import com.notifications.realtime.websocket.StompPrincipalHandshakeHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final InboundChannelInterceptor inboundChannelInterceptor;
    private final StompPrincipalHandshakeHandler stompPrincipalHandshakeHandler;

    public WebSocketConfig(
            InboundChannelInterceptor inboundChannelInterceptor,
            StompPrincipalHandshakeHandler stompPrincipalHandshakeHandler
    ) {
        this.inboundChannelInterceptor = inboundChannelInterceptor;
        this.stompPrincipalHandshakeHandler = stompPrincipalHandshakeHandler;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setHandshakeHandler(stompPrincipalHandshakeHandler)
                .setAllowedOriginPatterns("*")
                .withSockJS()
                .setHeartbeatTime(10_000L)
                .setDisconnectDelay(30_000L);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(inboundChannelInterceptor);
    }
}
