package com.aeromeet.service;

import com.aeromeet.dto.*;
import com.aeromeet.model.AppUser;
import com.aeromeet.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service public class AuthService {
    private final UserRepository users; private final PasswordEncoder passwords; private final JwtService jwt; private final GoogleIdentityService google;
    public AuthService(UserRepository users,PasswordEncoder passwords,JwtService jwt,GoogleIdentityService google){this.users=users;this.passwords=passwords;this.jwt=jwt;this.google=google;}
    public AuthResponse register(AuthRequest request){var email=request.email().trim().toLowerCase();if(users.existsByEmail(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");var name=request.name()==null||request.name().isBlank()?email.substring(0,email.indexOf('@')):request.name().trim();var user=users.save(new AppUser(email,name,passwords.encode(request.password())));return response(user);}
    public AuthResponse login(AuthRequest request){var user=users.findByEmail(request.email().trim().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));if(!passwords.matches(request.password(),user.getPasswordHash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");return response(user);}
    public AuthResponse googleLogin(String idToken){var identity=google.verify(idToken);var user=users.findByEmail(identity.email()).orElseGet(()->users.save(new AppUser(identity.email(),identity.name(),passwords.encode(java.util.UUID.randomUUID().toString()))));return response(user);}
    private AuthResponse response(AppUser user){return new AuthResponse(jwt.issue(user),user.getEmail(),user.getDisplayName());}
}
