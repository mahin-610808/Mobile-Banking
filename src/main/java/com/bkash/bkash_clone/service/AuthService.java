package com.bkash.bkash_clone.service;

import com.bkash.bkash_clone.dto.SignUpRequest;
import com.bkash.bkash_clone.dto.UserDTO;
import com.bkash.bkash_clone.model.Agent;
import com.bkash.bkash_clone.model.User;
import com.bkash.bkash_clone.repository.AgentRepository;
import com.bkash.bkash_clone.repository.UserRepository;
import com.bkash.bkash_clone.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final AgentRepository agentRepository;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       EmailService emailService,
                       AgentRepository agentRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.agentRepository = agentRepository;
    }

    // ==================== REGISTER ====================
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
        user.setEmailVerified(true);
        user.setUserType(request.getUserType());

        if ("AGENT".equals(request.getUserType())) {
            if (request.getBusinessName() == null || request.getBusinessName().isEmpty()) {
                throw new RuntimeException("Business name is required for Agent");
            }
            if (request.getNidNumber() == null || request.getNidNumber().isEmpty()) {
                throw new RuntimeException("NID number is required for Agent");
            }
            user.setBalance(new BigDecimal("50000.00"));
            user.setBusinessName(request.getBusinessName());
            user.setNidNumber(request.getNidNumber());
            user.setAgentCommission(new BigDecimal("0.50"));
            user.setTotalEarnings(BigDecimal.ZERO);
        } else {
            user.setBalance(BigDecimal.ZERO);
        }

        User savedUser = userRepository.save(user);

        if ("AGENT".equals(request.getUserType())) {
            Agent agent = new Agent();
            agent.setUser(savedUser);
            agent.setBusinessName(request.getBusinessName());
            agent.setNidNumber(request.getNidNumber());
            agent.setCommissionRate(new BigDecimal("0.50"));
            agent.setIsVerified(false);
            agentRepository.save(agent);
        }

        // Welcome Email
        try {
            String userType = "User";
            String balanceInfo = "Your balance is ৳0.00";
            if ("AGENT".equals(savedUser.getUserType())) {
                userType = "Agent";
                balanceInfo = "Your initial balance is ৳50,000.00";
            }

            String emailBody = String.format(
                    "Welcome to bKash, %s! 🎉\n\n" +
                            "Account Type: %s\n" +
                            "Your account has been created successfully.\n" +
                            "Phone: %s\n" +
                            "Email: %s\n" +
                            "%s\n\n" +
                            "You can now log in to your account and start using bKash.\n\n" +
                            "Thank you for choosing bKash.\n" +
                            "Best regards,\nbKash Team",
                    savedUser.getFullName(),
                    userType,
                    savedUser.getPhoneNumber(),
                    savedUser.getEmail() != null ? savedUser.getEmail() : "Not provided",
                    balanceInfo
            );

            if (savedUser.getEmail() != null && !savedUser.getEmail().isEmpty()) {
                emailService.sendEmail(savedUser.getEmail(), "Welcome to bKash! 🎉", emailBody);
            }
        } catch (Exception e) {
            System.err.println("❌ Welcome email failed: " + e.getMessage());
        }

        return convertToDTO(savedUser);
    }

    // ==================== AUTHENTICATE ====================
    public String authenticateUser(String phoneNumber, String pin, String requestedUserType) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("🔍 ========== LOGIN ATTEMPT ==========");
        System.out.println("📱 Phone: " + phoneNumber);
        System.out.println("🔑 PIN entered: " + pin);
        System.out.println("🔑 Requested User Type: " + requestedUserType);
        System.out.println("👤 Actual User Type: " + user.getUserType());

        // ✅ User Type মিলিয়ে দেখুন
        if (!user.getUserType().equalsIgnoreCase(requestedUserType)) {
            System.out.println("❌ User Type mismatch!");
            throw new RuntimeException("Invalid login type. Please select correct option.");
        }

        System.out.println("🔑 Stored PIN Hash: " + user.getPinHash());
        boolean matches = passwordEncoder.matches(pin, user.getPinHash());
        System.out.println("🔍 PIN matches: " + matches);
        System.out.println("🔍 ========== LOGIN ATTEMPT END ==========");

        if (!matches) {
            throw new RuntimeException("Invalid PIN");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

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
        dto.setUserType(user.getUserType());
        return dto;
    }

    // ==================== FORGOT PIN ====================
    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    @Transactional
    public void sendOtpForPinReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));

        String otp = generateOtp();
        user.setResetOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        String emailBody = String.format(
                "Dear %s,\n\n" +
                        "Your OTP for PIN reset is: %s\n\n" +
                        "This OTP is valid for 10 minutes.\n\n" +
                        "Thank you,\nbKash Team",
                user.getFullName(), otp
        );

        emailService.sendEmail(user.getEmail(), "PIN Reset OTP 🔐", emailBody);
        System.out.println("✅ OTP sent to: " + user.getEmail());
    }

    @Transactional
    public boolean verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));

        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired");
        }

        return true;
    }

    @Transactional
    public void resetPin(String email, String otp, String newPin) {
        System.out.println("🔍 ========== RESET PIN STARTED ==========");
        System.out.println("📧 Email: " + email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));
        System.out.println("👤 User: " + user.getPhoneNumber());
        System.out.println("🔑 Old PIN Hash: " + user.getPinHash());

        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired");
        }

        String encodedNewPin = passwordEncoder.encode(newPin);
        System.out.println("🔑 New PIN (raw): " + newPin);
        System.out.println("🔑 New PIN Hash: " + encodedNewPin);
        System.out.println("📏 Hash Length: " + encodedNewPin.length());

        user.setPinHash(encodedNewPin);
        user.setResetOtp(null);
        user.setOtpExpiry(null);

        User savedUser = userRepository.save(user);
        System.out.println("✅ User saved with ID: " + savedUser.getId());
        System.out.println("✅ Stored PIN Hash: " + savedUser.getPinHash());
        System.out.println("🔍 ========== RESET PIN COMPLETED ==========");

        String emailBody = String.format(
                "Dear %s,\n\n" +
                        "Your PIN has been reset successfully.\n\n" +
                        "Thank you,\nbKash Team",
                user.getFullName()
        );

        emailService.sendEmail(user.getEmail(), "PIN Reset Successful ✅", emailBody);
    }
}