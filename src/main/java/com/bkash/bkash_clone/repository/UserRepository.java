package com.bkash.bkash_clone.repository;



import com.bkash.bkash_clone.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<User> findByEmail(String email);
    // ✅ নতুন মেথড যোগ করুন
    Optional<User> findByVerificationToken(String verificationToken);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
}