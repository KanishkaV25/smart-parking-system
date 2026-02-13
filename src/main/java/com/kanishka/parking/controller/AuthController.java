package com.kanishka.parking.controller;

import com.kanishka.parking.dto.AuthRequest;
import com.kanishka.parking.dto.AuthResponse;
import com.kanishka.parking.model.Role;
import com.kanishka.parking.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService service;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(service.login(request));
    }
    
    // Endpoint for testing/setup - in real world would be protected or disabled
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody AuthRequest request) {
        service.register(request, Role.OPERATOR); // Default to operator
        return ResponseEntity.ok().build();
    }
}
