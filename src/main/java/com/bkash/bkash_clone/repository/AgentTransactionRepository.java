package com.bkash.bkash_clone.repository;

import com.bkash.bkash_clone.model.Agent;
import com.bkash.bkash_clone.model.AgentTransaction;
import com.bkash.bkash_clone.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentTransactionRepository extends JpaRepository<AgentTransaction, Long> {

    // ✅ Agent এর সব ট্রানজেকশন (তারিখ অনুযায়ী)
    List<AgentTransaction> findByAgentOrderByCreatedAtDesc(Agent agent);

    // ✅ ✅ নতুন মেথড - User এর Agent Transactions (তারিখ অনুযায়ী)
    List<AgentTransaction> findByUserOrderByCreatedAtDesc(User user);

    // ✅ Agent এবং Transaction Type অনুযায়ী
    List<AgentTransaction> findByAgentAndTransactionTypeOrderByCreatedAtDesc(Agent agent, String transactionType);

    // ✅ Agent এবং User অনুযায়ী (প্রয়োজনে)
    List<AgentTransaction> findByAgentAndUserOrderByCreatedAtDesc(Agent agent, User user);
}