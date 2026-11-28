package com.commonroom.social;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final ConcurrentHashMap<String, Long> sessions = new ConcurrentHashMap<>();
    AuthService(UserRepository users) { this.users = users; }
    String createGuestSession() {
        String handle = "guest_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String randomPassword = UUID.randomUUID().toString();
        UserAccount guest = users.save(new UserAccount(handle, handle + "@guest.local", encoder.encode(randomPassword), "Guest"));
        return issue(guest);
    }
    String register(String username, String email, String password, String displayName) {
        if (users.findByUsername(username).isPresent() || users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email is already in use");
        UserAccount user = users.save(new UserAccount(username, email, encoder.encode(password), displayName));
        return issue(user);
    }
    String login(String username, String password) {
        UserAccount user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!encoder.matches(password, user.passwordHash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        return issue(user);
    }
    private String issue(UserAccount user) { String token = UUID.randomUUID().toString(); sessions.put(token, user.id); return token; }
    UserAccount require(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in");
        Long id = sessions.get(authorization.substring(7));
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired. Please sign in again.");
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in"));
    }
}
