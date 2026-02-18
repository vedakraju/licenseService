package com.example.licenseService.adapters.rest;

import com.example.licenseService.entity.User;
import com.example.licenseService.service.JwtService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/login")
public class AuthenticationController {

    public AuthenticationController(AuthenticationManager authenticationManager, JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/loginUser")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        log.info("login details : {}", request.getUsername());
        try {
            Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),
                                                                                                             request.getPassword()));
            String token = jwtService.generateToken((User) auth.getPrincipal());
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            log.error("Login failed: {}", e.getMessage(), e);
            return ResponseEntity.status(401).body("Authentication failed: " + e.getCause());
        }

    }

    @Data
    public static class LoginRequest {

        private String username;
        private String password;

    }

}
