package com.example.hrms.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        @SuppressWarnings("unused")
		String email = request.get("email");
        @SuppressWarnings("unused")
		String password = request.get("password");
        
        // For testing, accept any credentials
        // In production, validate against database
        
        Map<String, String> response = new HashMap<>();
        response.put("token", "test-jwt-token-" + System.currentTimeMillis());
        response.put("tokenType", "Bearer");
        response.put("message", "Login successful");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Map<String, String> request) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("userId", "1");
        
        return ResponseEntity.ok(response);
    }
}