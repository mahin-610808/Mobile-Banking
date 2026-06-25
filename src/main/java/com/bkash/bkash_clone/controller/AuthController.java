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
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}