package com.bkash.bkash_clone.repository;

import com.bkash.bkash_clone.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationToken(String verificationToken);

    // ✅ OTP খোঁজার মেথড
    Optional<User> findByResetOtp(String otp);

    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
}