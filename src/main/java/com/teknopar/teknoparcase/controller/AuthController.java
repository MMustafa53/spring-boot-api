package com.teknopar.teknoparcase.controller;

import com.teknopar.teknoparcase.dto.AuthRequest;
import com.teknopar.teknoparcase.dto.AuthResponse;
import com.teknopar.teknoparcase.dto.JwtResponse;
import com.teknopar.teknoparcase.repository.RoleRepository;
import com.teknopar.teknoparcase.repository.UserRepository;
import com.teknopar.teknoparcase.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody AuthRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

}
