package com.fooddelivery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.DelegatingWebSocketMessageBrokerConfiguration;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// WebSocket = persistent connection between browser and server
//Normal HTTP: browser asks → server replies → connection closes
//WebSocket:   browser connects → connection stays open → server can PUSH anytime
//
//STOMP = protocol that runs ON TOP of WebSocket
//Like HTTP has GET/POST, STOMP has SUBSCRIBE/SEND
//Think: WebSocket = phone line, STOMP = the language spoken
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	
			@Override
			public void configureMessageBroker(MessageBrokerRegistry config) {
				
				// ── In-memory message broker ──────────────────────────────────
		        // /topic = broadcast — many subscribers receive the message
		        //   Example: /topic/restaurant/5/new-order
		        //   All restaurant staff connected to this topic receive new order alerts
		        //
		        // /queue = point-to-point — one specific user receives it
		        //   Example: /user/queue/order-updates
		        //   Only the customer who placed the order receives status updates
				config.enableSimpleBroker("/topic","/queue");
				
				 // ── Application prefix ────────────────────────────────────────
		        // Client sends messages TO server using /app prefix
		        // Example: stompClient.send("/app/chat", ...) → goes to @MessageMapping
				config.setApplicationDestinationPrefixes("/app");
				
				// ── User prefix ───────────────────────────────────────────────
		        // Used for user-specific messaging
		        // /user/queue/order-updates → Spring routes to specific user's session
				config.setUserDestinationPrefix("/user");
				
			}
			@Override
			public void registerStompEndpoints(StompEndpointRegistry registry) {
				
				
				// ── WebSocket connection endpoint ─────────────────────────────
		        // Browser connects to this URL to establish WebSocket connection
		        // const socket = new SockJS('/ws');
		        //
		        // SockJS = fallback library
		        // If browser supports WebSocket → uses WebSocket
		        // If browser doesn't → falls back to long-polling (still works)
				
				registry.addEndpoint("/ws")
				.setAllowedOriginPatterns("*")// allow all origins (dev mode)
				.withSockJS();
			}
			
			
}
