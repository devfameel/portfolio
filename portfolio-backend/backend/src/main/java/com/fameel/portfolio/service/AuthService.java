package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.AuthResponce;
import com.fameel.portfolio.dtos.CreateUser;
import com.fameel.portfolio.dtos.LoginRequest;
import com.fameel.portfolio.dtos.Role;
import com.fameel.portfolio.entity.User;
import com.fameel.portfolio.repository.UserRepository;
import com.fameel.portfolio.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    // ─── Register ───────────────────────────────────────────────────────────────

    public AuthResponce register(CreateUser request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already in use: " + request.email());
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        User saved = userRepository.save(user);

        String token = jwtService.generateToken(
                saved.getEmail(),
                saved.getRole().name(),
                saved.getId()
        );

        return new AuthResponce(
                token,
                "Bearer",
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name()
        );
    }

    // ─── Login ──────────────────────────────────────────────────────────────────

    public AuthResponce login(LoginRequest request) {

        // Throws BadCredentialsException if email/password wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Load user to build token
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name(),
                user.getId()
        );

        return new AuthResponce(
                token,
                "Bearer",
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
