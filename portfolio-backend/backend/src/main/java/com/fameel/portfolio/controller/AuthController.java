package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.AuthResponce;
import com.fameel.portfolio.dtos.CreateUser;
import com.fameel.portfolio.dtos.LoginRequest;
import com.fameel.portfolio.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")          // adjust origin in production
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthResponce> register(
            @Valid @RequestBody CreateUser request) {

        AuthResponce response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponce> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponce response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    // GET /api/auth/me  — example protected endpoint (requires valid JWT)
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me() {
        return ResponseEntity.ok(Map.of("message", "You are authenticated!"));
    }
}
