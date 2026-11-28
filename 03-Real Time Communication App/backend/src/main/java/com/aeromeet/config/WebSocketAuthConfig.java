package com.aeromeet.config;

import com.aeromeet.service.JwtService;
import com.aeromeet.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
public class WebSocketAuthConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtService jwt; private final UserRepository users;
    public WebSocketAuthConfig(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
    @Override public void configureClientInboundChannel(ChannelRegistration registration){
        registration.interceptors(new ChannelInterceptor(){
            @Override public Message<?> preSend(Message<?> message,MessageChannel channel){
                var accessor=MessageHeaderAccessor.getAccessor(message,StompHeaderAccessor.class);
                if(accessor!=null&&StompCommand.CONNECT.equals(accessor.getCommand())){
                    var header=accessor.getFirstNativeHeader("Authorization");
                    if(header==null||!header.startsWith("Bearer "))throw new AccessDeniedException("Authentication required");
                    try{var email=jwt.subject(header.substring(7));if(!users.existsByEmail(email))throw new AccessDeniedException("Account not found");accessor.setUser(()->email);}
                    catch(JwtException ex){throw new AccessDeniedException("Invalid session token");}
                }
                return message;
            }
        });
    }
}
