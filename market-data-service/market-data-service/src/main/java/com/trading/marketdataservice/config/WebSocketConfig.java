package com.trading.marketdataservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * How it works:
 * 1. Client connects to /ws endpoint
 * 2. Client subscribes to /topic/prices/{symbol}
 * second points is that the client subscribes to a specific topic for a stock symbol, allowing it to receive updates only for that particular stock. This subscription mechanism enables efficient communication between the server and clients, as clients can choose which stocks they are interested in and receive real-time updates without unnecessary data being sent for other stocks.
 * 3. Server publishes price updates to that topic
 * 4. Client receives updated in real tme - no polling needed
 *
 *
 * This is exactly how Zerodha/ Robinhood/ Groww stream real time prices
 */

// config files are for configuring the application. They can include settings for database connections, security, caching, and other aspects of the application. Config files help to centralize configuration and make it easier to manage and modify settings without changing the codebase.
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    // override is nothing but a way to tell the compiler that we are providing our own implementation of a method that is already defined in the parent class or interface. In this case, we are overriding methods from the WebSocketMessageBrokerConfigurer interface to customize the WebSocket configuration for our application.
// here we need to override 2 methods - registerStompEndpoints and configureMessageBroker. The first method is for registering the endpoint that clients will use to connect to the WebSocket server. The second method is for configuring the message broker that will handle the routing of messages between clients and the server.

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        // Topics prefixed with /topic -> broadcast to all subscribers
        registry.enableSimpleBroker("/topic");

        // Application destination prefix
        // Client messages to /app/** are routed to @MessageMapping methods
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        // Websocket endpoint - clients connect here
        // SockJS fallback for browsers that don't support WebSocket

        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
