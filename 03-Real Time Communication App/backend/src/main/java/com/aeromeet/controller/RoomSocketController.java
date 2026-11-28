package com.aeromeet.controller;

import com.aeromeet.dto.ChatMessage;
import com.aeromeet.dto.SignalMessage;
import com.aeromeet.model.RoomMessage;
import com.aeromeet.repository.UserRepository;
import com.aeromeet.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class RoomSocketController {
    private final SimpMessagingTemplate broker;
    private final MeetingService meetings;
    private final UserRepository users;
    private final Map<String, Map<String, String>> roomSessions = new ConcurrentHashMap<>();
    private final Map<String, String> sessionRooms = new ConcurrentHashMap<>();

    public RoomSocketController(SimpMessagingTemplate broker, MeetingService meetings, UserRepository users) {
        this.broker = broker;
        this.meetings = meetings;
        this.users = users;
    }

    @MessageMapping("/rooms/{roomId}/message")
    public void message(@DestinationVariable String roomId, @Valid ChatMessage message, Principal principal) {
        requireUser(principal);
        RoomMessage saved = meetings.saveMessage(roomId, principal.getName(), message);
        broker.convertAndSend("/topic/rooms/" + roomId, new ChatMessage("chat", saved.getAuthor(), saved.getText()));
    }

    @MessageMapping("/rooms/{roomId}/signal")
    public void signal(@DestinationVariable String roomId, SignalMessage signal, Principal principal, StompHeaderAccessor accessor) {
        requireUser(principal);
        meetings.require(roomId);
        String email = principal.getName();
        String sessionId = accessor.getSessionId();
        if ("join".equals(signal.type())) {
            join(roomId, email, sessionId);
            return;
        }
        if ("leave".equals(signal.type())) {
            leave(roomId, email, sessionId);
            return;
        }
        // Identity and destination are server supplied; clients cannot impersonate another participant.
        broker.convertAndSend("/topic/rooms/" + roomId,
                new SignalMessage(signal.type(), email, signal.target(), signal.sdp(), signal.candidate(), signal.sdpMid(), signal.sdpMLineIndex()));
    }

    private void join(String roomId, String email, String sessionId) {
        if (sessionId == null) return;
        Map<String, String> members = roomSessions.computeIfAbsent(roomId, ignored -> new ConcurrentHashMap<>());
        synchronized (members) {
            List<String> existing = members.values().stream().filter(name -> !name.equals(email)).distinct()
                    .map(this::participantEntry).toList();
            members.put(sessionId, email);
            sessionRooms.put(sessionId, roomId);
            broker.convertAndSendToUser(email, "/queue/rooms/" + roomId,
                    new SignalMessage("participants", "server", email, null, String.join("\n", existing), null, null));
            broker.convertAndSend("/topic/rooms/" + roomId,
                    new SignalMessage("join", email, null, null, displayName(email), null, null));
        }
    }

    private String participantEntry(String email) {
        return email + "\t" + displayName(email);
    }

    private String displayName(String email) {
        return users.findByEmail(email).map(user -> user.getDisplayName()).orElse(email);
    }

    private void leave(String roomId, String email, String sessionId) {
        if (sessionId == null) return;
        Map<String, String> members = roomSessions.get(roomId);
        if (members == null) return;
        synchronized (members) {
            members.remove(sessionId);
            sessionRooms.remove(sessionId);
            if (members.values().stream().noneMatch(email::equals)) {
                broker.convertAndSend("/topic/rooms/" + roomId,
                        new SignalMessage("leave", email, null, null, null, null, null));
            }
            if (members.isEmpty()) roomSessions.remove(roomId, members);
        }
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        String roomId = sessionRooms.get(sessionId);
        if (roomId == null) return;
        Map<String, String> members = roomSessions.get(roomId);
        String email = members == null ? null : members.get(sessionId);
        if (email != null) leave(roomId, email, sessionId);
    }

    private void requireUser(Principal principal) {
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Authentication required");
    }
}
