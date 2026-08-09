package com.bkash.bkash_clone.service;

import com.bkash.bkash_clone.model.Agent;
import com.bkash.bkash_clone.model.AgentTransaction;
import com.bkash.bkash_clone.model.User;
import com.bkash.bkash_clone.repository.AgentRepository;
import com.bkash.bkash_clone.repository.AgentTransactionRepository;
import com.bkash.bkash_clone.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AgentService {

    private static final Logger logger = LoggerFactory.getLogger(AgentService.class);

    private final AgentRepository agentRepository;
    private final UserRepository userRepository;
    private final AgentTransactionRepository agentTransactionRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public AgentService(AgentRepository agentRepository,
                        UserRepository userRepository,
                        AgentTransactionRepository agentTransactionRepository,
                        EmailService emailService,
                        PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.userRepository = userRepository;
        this.agentTransactionRepository = agentTransactionRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    public Agent getAgentByPhone(String agentPhone) {
        logger.info("🔍 Searching Agent by phone: {}", agentPhone);
        return agentRepository.findByUser_PhoneNumber(agentPhone)
                .orElseThrow(() -> {
                    logger.error("❌ Agent not found: {}", agentPhone);
                    return new RuntimeException("Agent not found with phone: " + agentPhone);
                });
    }

    public boolean verifyAgentPin(String agentPhone, String pin) {
        logger.info("🔐 Verifying PIN for Agent: {}", agentPhone);
        Agent agent = getAgentByPhone(agentPhone);
        boolean isValid = passwordEncoder.matches(pin, agent.getUser().getPinHash());
        logger.info("PIN Valid: {}", isValid);
        return isValid;
    }

    @Transactional
    public AgentTransaction cashInByAgent(String agentPhone, String userPhone, BigDecimal amount) {
        // ✅ Negative Amount Check
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

        logger.info("========== CASH IN PROCESS STARTED ==========");
        logger.info("Agent Phone: {}", agentPhone);
        logger.info("User Phone: {}", userPhone);
        logger.info("Amount: {}", amount);

        try {
            Agent agent = getAgentByPhone(agentPhone);
            logger.info("✅ Agent Found: {}", agent.getBusinessName());

            User user = userRepository.findByPhoneNumber(userPhone)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userPhone));
            logger.info("✅ User Found: {}", user.getFullName());

            if (agent.getUser().getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient balance in agent account. Available: " + agent.getUser().getBalance());
            }

            BigDecimal commission = amount.multiply(agent.getCommissionRate())
                    .divide(new BigDecimal("100"));
            logger.info("💰 Commission: {}", commission);

            // Agent Balance Update (টাকা কমবে)
            agent.getUser().setBalance(agent.getUser().getBalance().subtract(amount));
            agent.setTotalEarnings(agent.getTotalEarnings().add(commission));
            agent.setTotalTransactions(agent.getTotalTransactions() + 1);

            // User Balance Update (টাকা বাড়বে)
            user.setBalance(user.getBalance().add(amount));

            logger.info("💾 Saving Agent: {}", agent.getUser().getBalance());
            userRepository.save(agent.getUser());

            logger.info("💾 Saving User: {}", user.getBalance());
            userRepository.save(user);

            logger.info("💾 Saving Agent Profile");
            agentRepository.save(agent);

            // Transaction Create (Agent হিস্টোরিতে Negative Amount)
            AgentTransaction transaction = new AgentTransaction();
            transaction.setAgent(agent);
            transaction.setUser(user);
            transaction.setTransactionType("CASH_IN");
            transaction.setAmount(amount.negate());
            transaction.setCommission(commission);
            transaction.setDescription("Cash in to user: " + user.getFullName());
            transaction.setReference("AGENT_CASHIN_" + System.currentTimeMillis());

            logger.info("💾 Saving Transaction...");
            AgentTransaction savedTransaction = agentTransactionRepository.save(transaction);
            logger.info("✅ Transaction Saved with ID: {}", savedTransaction.getId());

            try {
                if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                    String emailBody = String.format(
                            "Dear %s,\n\n" +
                                    "Cash In successful!\n" +
                                    "Amount: ৳%s\n" +
                                    "Agent: %s\n" +
                                    "New Balance: ৳%s\n\n" +
                                    "Thank you for using bKash.",
                            user.getFullName(),
                            amount.toString(),
                            agent.getBusinessName(),
                            user.getBalance().toString()
                    );
                    emailService.sendEmail(user.getEmail(), "Cash In Successful 💰", emailBody);
                    logger.info("📧 Email sent to: {}", user.getEmail());
                } else {
                    logger.warn("⚠️ User has no email, skipping email notification");
                }
            } catch (Exception e) {
                logger.warn("⚠️ Email failed but transaction completed: {}", e.getMessage());
            }

            logger.info("========== CASH IN PROCESS COMPLETED ==========");
            return savedTransaction;

        } catch (Exception e) {
            logger.error("❌ Cash In Error: ", e);
            throw e;
        }
    }

    @Transactional
    public AgentTransaction payBill(String agentPhone, String userPhone,
                                    String billType, BigDecimal amount, String reference) {
        // ✅ Negative Amount Check
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

        Agent agent = getAgentByPhone(agentPhone);
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance in user account");
        }

        BigDecimal fee = amount.multiply(new BigDecimal("0.01"));
        BigDecimal totalDeduction = amount.add(fee);

        user.setBalance(user.getBalance().subtract(totalDeduction));

        BigDecimal commission = amount.multiply(agent.getCommissionRate())
                .divide(new BigDecimal("100"));
        agent.setTotalEarnings(agent.getTotalEarnings().add(commission));
        agent.setTotalTransactions(agent.getTotalTransactions() + 1);

        userRepository.save(user);
        agentRepository.save(agent);

        AgentTransaction transaction = new AgentTransaction();
        transaction.setAgent(agent);
        transaction.setUser(user);
        transaction.setTransactionType(billType);
        transaction.setAmount(amount);
        transaction.setFee(fee);
        transaction.setCommission(commission);
        transaction.setDescription(billType.replace("_", " ") + " payment via agent");
        transaction.setReference(reference);

        try {
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                String billName = billType.replace("_", " ");
                String emailBody = String.format(
                        "Dear %s,\n\n" +
                                "%s payment successful!\n" +
                                "Amount: ৳%s\n" +
                                "Fee: ৳%s\n" +
                                "Reference: %s\n" +
                                "New Balance: ৳%s\n\n" +
                                "Thank you for using bKash.",
                        user.getFullName(),
                        billName,
                        amount.toString(),
                        fee.toString(),
                        reference,
                        user.getBalance().toString()
                );
                emailService.sendEmail(user.getEmail(), billName + " Payment Successful ✅", emailBody);
            }
        } catch (Exception e) {
            logger.warn("⚠️ Email failed: {}", e.getMessage());
        }

        return agentTransactionRepository.save(transaction);
    }

    public List<AgentTransaction> getAgentTransactions(String agentPhone) {
        Agent agent = getAgentByPhone(agentPhone);
        return agentTransactionRepository.findByAgentOrderByCreatedAtDesc(agent);
    }

    public Map<String, Object> getAgentProfile(String agentPhone) {
        Agent agent = getAgentByPhone(agentPhone);

        logger.info("💰 Agent Balance from DB: {}", agent.getUser().getBalance());

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", agent.getId());
        profile.put("businessName", agent.getBusinessName());
        profile.put("commissionRate", agent.getCommissionRate());
        profile.put("totalEarnings", agent.getTotalEarnings());
        profile.put("totalTransactions", agent.getTotalTransactions());
        profile.put("rating", agent.getRating());
        profile.put("isVerified", agent.getIsVerified());
        profile.put("balance", agent.getUser().getBalance());
        profile.put("fullName", agent.getUser().getFullName());
        profile.put("phoneNumber", agent.getUser().getPhoneNumber());

        logger.info("✅ Profile Data: {}", profile);
        return profile;
    }
}