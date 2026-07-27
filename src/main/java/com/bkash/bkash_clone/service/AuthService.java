package com.bkash.bkash_clone.service;

import com.bkash.bkash_clone.dto.SignUpRequest;
import com.bkash.bkash_clone.dto.UserDTO;
import com.bkash.bkash_clone.model.User;
import com.bkash.bkash_clone.repository.UserRepository;
import com.bkash.bkash_clone.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @Transactional
    public UserDTO registerUser(SignUpRequest request) {
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already registered");
            }
        }

        User user = new User();
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPinHash(passwordEncoder.encode(request.getPin()));
        user.setBalance(BigDecimal.ZERO);
        user.setActive(true);
        user.setEmailVerified(true); // ✅ সরাসরি true (Verification দরকার নেই)

        User savedUser = userRepository.save(user);

        // ✅ শুধু Confirmation Email পাঠান (Verification Link ছাড়া)
        try {
            String emailBody = String.format(
                    "Welcome to bKash, %s! 🎉\n\n" +
                            "Your account has been created successfully.\n" +
                            "Phone: %s\n" +
                            "Email: %s\n\n" +
                            "You can now log in to your account and start using bKash.\n\n" +
                            "Thank you for choosing bKash.\n" +
                            "Best regards,\nbKash Team",
                    savedUser.getFullName(),
                    savedUser.getPhoneNumber(),
                    savedUser.getEmail()
            );

            emailService.sendEmail(
                    savedUser.getEmail(),
                    "Welcome to bKash! 🎉",
                    emailBody
            );

            System.out.println("✅ Welcome email sent to: " + savedUser.getEmail());

        } catch (Exception e) {
            System.err.println("❌ Welcome email failed: " + e.getMessage());
        }

        return convertToDTO(savedUser);
    }

    public String authenticateUser(String phoneNumber, String pin) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(pin, user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

        // ✅ Email Verified চেক করার দরকার নেই (সরাসরি true)
        return jwtUtil.generateToken(user.getPhoneNumber());
    }

    public UserDTO getUserByPhone(String phoneNumber) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDTO(user);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setBalance(user.getBalance());
        return dto;
    }
}