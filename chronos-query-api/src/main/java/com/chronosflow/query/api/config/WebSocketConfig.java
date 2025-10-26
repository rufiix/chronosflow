package com.chronosflow.query.api.config;

import com.chronosflow.query.api.websocket.FraudAlertWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final FraudAlertWebSocketHandler fraudAlertWebSocketHandler;

    public WebSocketConfig(FraudAlertWebSocketHandler fraudAlertWebSocketHandler) {
        this.fraudAlertWebSocketHandler = fraudAlertWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(fraudAlertWebSocketHandler, "/api/v1/analytics/realtime").setAllowedOrigins("*");
    }
}
