package com.glassmart.store.service;

import com.glassmart.store.model.StoreUser;
import com.glassmart.store.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder;
    public AuthService(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
    public StoreUser register(String name,String email,String password){
        if(name==null||name.isBlank()||email==null||password==null||password.length()<8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid name, email and password (8+ characters).");
        String normalized=email.trim().toLowerCase();
        if(!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid name, email and password (8+ characters).");
        if(users.findByEmailIgnoreCase(normalized).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with that email already exists.");
        return users.save(new StoreUser(name.trim(),normalized,encoder.encode(password)));
    }
    public StoreUser login(String email,String password){
        if(email==null||password==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect.");
        StoreUser user=users.findByEmailIgnoreCase(email.trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect."));
        if(!encoder.matches(password,user.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect.");
        return user;
    }
    public StoreUser findByEmail(String email){return users.findByEmailIgnoreCase(email).orElse(null);}
}
