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
            String message = "Registration successful. ";
            if ("AGENT".equals(request.getUserType())) {
                message += "Agent account created successfully!";
            } else {
                message += "Welcome to bKash!";
            }
            return ResponseEntity.ok(new AuthResponse(null, message, user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(null, e.getMessage(), null));
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody Map<String, String> request) {
        try {
            String phoneNumber = request.get("phoneNumber");
            String pin = request.get("pin");
            String userType = request.getOrDefault("userType", "USER"); // ✅ User Type নিন

            System.out.println("📞 Login Request - Phone: " + phoneNumber + ", Type: " + userType);

            String token = authService.authenticateUser(phoneNumber, pin, userType);
            UserDTO user = authService.getUserByPhone(phoneNumber);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("message", "Login successful");
            response.put("user", user);
            response.put("userType", user.getUserType());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Login Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new AuthResponse(null, e.getMessage(), null));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            String phoneNumber = authentication.getName();
            UserDTO user = authService.getUserByPhone(phoneNumber);

            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("fullName", user.getFullName());
            response.put("phoneNumber", user.getPhoneNumber());
            response.put("email", user.getEmail());
            response.put("balance", user.getBalance());
            response.put("userType", user.getUserType());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("success", "false");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // ==================== FORGOT PIN API ====================

    @PostMapping("/forgot-pin")
    public ResponseEntity<?> forgotPin(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            System.out.println("📧 Forgot PIN request for email: " + email);
            authService.sendOtpForPinReset(email);
            Map<String, String> response = new HashMap<>();
            response.put("message", "OTP sent to your registered email");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Forgot PIN Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            boolean isValid = authService.verifyOtp(email, otp);
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            response.put("message", "OTP verified successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reset-pin")
    public ResponseEntity<?> resetPin(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            String newPin = request.get("newPin");
            authService.resetPin(email, otp, newPin);
            Map<String, String> response = new HashMap<>();
            response.put("message", "PIN reset successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}