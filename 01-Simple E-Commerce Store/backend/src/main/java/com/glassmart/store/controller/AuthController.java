package com.glassmart.store.controller;

import com.glassmart.store.model.StoreUser;
import com.glassmart.store.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    public record Credentials(String name,String email,String password) {}
    private Map<String,Object> view(StoreUser user){return Map.of("id",user.getId(),"name",user.getName(),"email",user.getEmail());}
    @PostMapping("/register") public Map<String,Object> register(@RequestBody Credentials data,HttpServletRequest request){
        StoreUser user=auth.register(data.name(),data.email(),data.password()); request.getSession(true).setAttribute("email",user.getEmail()); return view(user);
    }
    @PostMapping("/login") public Map<String,Object> login(@RequestBody Credentials data,HttpServletRequest request){
        StoreUser user=auth.login(data.email(),data.password()); request.getSession(true).setAttribute("email",user.getEmail()); return view(user);
    }
    @GetMapping("/me") public Map<String,Object> me(HttpSession session){
        Object email=session.getAttribute("email"); StoreUser user=email==null?null:auth.findByEmail(email.toString());
        if(user==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in."); return view(user);
    }
    @PostMapping("/logout") public Map<String,String> logout(HttpSession session){session.invalidate();return Map.of("message","Signed out.");}
}
