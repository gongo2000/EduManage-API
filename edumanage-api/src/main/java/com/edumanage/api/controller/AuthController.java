package com.edumanage.api.controller;

import com.edumanage.api.dto.*;
import com.edumanage.api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager auth;
    private final JwtService jwt;

    public AuthController(AuthenticationManager auth, JwtService jwt) {
        this.auth = auth;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        return ResponseEntity.ok(new LoginResponse(jwt.generar(req.username()), "Bearer", req.username()));
    }
}
