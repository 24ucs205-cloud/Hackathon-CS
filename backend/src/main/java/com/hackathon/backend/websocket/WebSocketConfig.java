
package com.hackathon.backend.websocket;

import com.hackathon.backend.model.User;
import com.hackathon.backend.repository.UserRepository;
import com.hackathon.backend.security.JwtService;
import com.hackathon.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        registry.enableSimpleBroker(
            "/topic"
        );

        registry.setApplicationDestinationPrefixes(
            "/app"
        );
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        String[] origins = allowedOrigins
            .split(",");

        for (int i = 0; i < origins.length; i++) {
            origins[i] = origins[i].trim();
        }

        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns(origins)
            .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor == null) {
                    return message;
                }

                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String authHeader = accessor.getFirstNativeHeader("Authorization");
                    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                        throw new MessagingException("Missing Authorization header for WebSocket connection");
                    }

                    String token = authHeader.substring(7);
                    if (!jwtService.isValid(token)) {
                        throw new MessagingException("Invalid or expired WebSocket token");
                    }

                    String userId = jwtService.extractUserId(token);
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new MessagingException("User not found for WebSocket token"));

                    UserPrincipal principal = new UserPrincipal(user);
                    Authentication auth = new UsernamePasswordAuthenticationToken(
                            principal, null, principal.getAuthorities()
                    );
                    accessor.setUser(auth);
                } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                    String destination = accessor.getDestination();
                    if (destination != null && (destination.startsWith("/topic/alerts")
                            || destination.startsWith("/topic/submissions"))) {
                        if (!(accessor.getUser() instanceof Authentication auth)) {
                            throw new AccessDeniedException("Authentication required");
                        }
                        boolean privileged = auth.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                                        || a.getAuthority().equals("ROLE_JUDGE"));
                        if (!privileged) {
                            throw new AccessDeniedException("Insufficient permissions for topic " + destination);
                        }
                    }
                }

                return message;
            }
        });
    }
}
