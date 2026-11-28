package com.aeromeet.controller;
import com.aeromeet.dto.*;
import com.aeromeet.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth; public AuthController(AuthService auth){this.auth=auth;}
 @PostMapping("/register") public AuthResponse register(@Valid @RequestBody AuthRequest request){return auth.register(request);}
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody AuthRequest request){return auth.login(request);}
 @PostMapping("/google") public AuthResponse google(@Valid @RequestBody GoogleAuthRequest request){return auth.googleLogin(request.idToken());}
}
