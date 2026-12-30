package com.motolink.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// WebSocket = o conexiune care ramane deschisa, prin care serverul poate trimite mesaje
// fara sa fie intrebat. STOMP este protocolul de deasupra: clientul se aboneaza la "canale".
//
// Clientul se conecteaza la /ws (cu cookie-ul de login) si se aboneaza la:
//   /user/queue/rides       - pozitia prietenilor aflati in Live Ride
//   /user/queue/sos         - alertele SOS ale prietenilor
//   /user/queue/sos-status  - cine a vazut alerta mea
// Prefixul /user inseamna ca fiecare primeste doar mesajele lui.
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue");
        registry.setUserDestinationPrefix("/user");
    }

    // Clientii doar asculta: datele se trimit prin REST, unde sunt validate. Fara regula asta,
    // un user ar putea trimite el insusi mesaje false (ex. un SOS) direct catre canale.
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor headers = StompHeaderAccessor.wrap(message);
                if (StompCommand.SEND.equals(headers.getCommand())) {
                    throw new AccessDeniedException("Datele se trimit prin REST, nu prin WebSocket");
                }
                if (StompCommand.SUBSCRIBE.equals(headers.getCommand())
                        && (headers.getDestination() == null || !headers.getDestination().startsWith("/user/"))) {
                    throw new AccessDeniedException("Te poti abona doar la canalele proprii (/user/...)");
                }
                return message;
            }
        });
    }
}
