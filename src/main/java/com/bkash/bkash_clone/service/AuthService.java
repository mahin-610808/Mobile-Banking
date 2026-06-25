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

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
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

        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    public String authenticateUser(String phoneNumber, String pin) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow();

        if (!passwordEncoder.matches(pin, user.getPinHash())) {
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
        return dto;
    }
}