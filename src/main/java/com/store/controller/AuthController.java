package com.store.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.store.services.UserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173") // 🔥 VITE ALLOW
public class AuthController {

    @Autowired
    private UserService userService;

    // 🔐 LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        String token = userService.signin(
                request.getUsername(),
                request.getPassword()
        );

        if (token == null) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "Invalid credentials"));
        }

        Map<String, String> response = new HashMap<>();
        response.put("token", token); // Bearer eyJhbGciOi...

        return ResponseEntity.ok(response);
    }

    // 📝 SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody LoginRequest request) {

        try {
            userService.signup(
                    request.getUsername(),
                    request.getPassword()
            );
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }

        // auto-login after signup
        String token = userService.signin(
                request.getUsername(),
                request.getPassword()
        );

        return ResponseEntity.ok(Map.of("token", token));
    }
}
