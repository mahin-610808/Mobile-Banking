
package com.bkash.bkash_clone.repository;

import com.bkash.bkash_clone.model.Agent;
import com.bkash.bkash_clone.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {
    Optional<Agent> findByUser(User user);
    Optional<Agent> findByUser_PhoneNumber(String phoneNumber);
    Optional<Agent> findByNidNumber(String nidNumber);
    boolean existsByNidNumber(String nidNumber);
}