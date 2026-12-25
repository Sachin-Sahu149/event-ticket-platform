package com.sachin.eventplatform.auth.controller;

import com.sachin.eventplatform.auth.dto.LoginRequest;
import com.sachin.eventplatform.auth.dto.LoginResponse;
import com.sachin.eventplatform.auth.dto.RegisterRequest;
import com.sachin.eventplatform.auth.dto.RegisterResponse;
import com.sachin.eventplatform.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        System.out.println("reached the server ");
        RegisterResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse loginResponse = userService.login(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(loginResponse);
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<RegisterResponse> getCurrentUser(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(userService.getCurrentUser(userId));
    }

    // to test

    @GetMapping("/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> test() {
        System.out.println("admin-test , controller ");
        return ResponseEntity.status(HttpStatus.CREATED).body("Admin Access Successful");
    }
}

/***
    Done the authication

 */



