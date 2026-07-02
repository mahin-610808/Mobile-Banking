package com.bkash.bkash_clone.controller;

import com.bkash.bkash_clone.dto.AuthResponse;
import com.bkash.bkash_clone.dto.SignInRequest;
import com.bkash.bkash_clone.dto.SignUpRequest;
import com.bkash.bkash_clone.dto.UserDTO;
import com.bkash.bkash_clone.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequest request) {
        try {
            UserDTO user = authService.registerUser(request);
            return ResponseEntity.ok(new AuthResponse(null, "Registration successful", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(null, e.getMessage(), null));
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody SignInRequest request) {
        try {
            String token = authService.authenticateUser(request.getPhoneNumber(), request.getPin());
            UserDTO user = authService.getUserByPhone(request.getPhoneNumber());
            return ResponseEntity.ok(new AuthResponse(token, "Login successful", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(null, e.getMessage(), null));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            String phoneNumber = authentication.getName();
            UserDTO user = authService.getUserByPhone(phoneNumber);

            // ✅ ফ্রন্টএন্ডের সাথে সামঞ্জস্যপূর্ণ রেসপন্স
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("fullName", user.getFullName());
            response.put("phoneNumber", user.getPhoneNumber());
            response.put("email", user.getEmail());
            response.put("balance", user.getBalance());
           // response.put("createdAt", user.getCreatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("success", "false");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}