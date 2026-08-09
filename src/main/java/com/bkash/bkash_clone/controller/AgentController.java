package com.bkash.bkash_clone.controller;

import com.bkash.bkash_clone.model.Agent;
import com.bkash.bkash_clone.model.AgentTransaction;
import com.bkash.bkash_clone.service.AgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private static final Logger logger = LoggerFactory.getLogger(AgentController.class);

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/cashin")
    public ResponseEntity<?> cashInByAgent(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                logger.warn("❌ User not authenticated");
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();

            String userPhone = (String) request.get("userPhone");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String pin = (String) request.get("pin");

            logger.info("========== AGENT CASH IN ENDPOINT ==========");
            logger.info("📱 Agent Phone: {}", agentPhone);
            logger.info("👤 User Phone: {}", userPhone);
            logger.info("💰 Amount: {}", amount);

            if (!agentService.verifyAgentPin(agentPhone, pin)) {
                logger.warn("❌ Invalid PIN for Agent: {}", agentPhone);
                return ResponseEntity.badRequest().body("Invalid PIN");
            }

            Agent agent = agentService.getAgentByPhone(agentPhone);
            if (agent.getUser().getBalance().compareTo(amount) < 0) {
                logger.warn("❌ Insufficient balance: Available={}", agent.getUser().getBalance());
                return ResponseEntity.badRequest().body("Insufficient balance in agent account. Available: " + agent.getUser().getBalance());
            }

            AgentTransaction transaction = agentService.cashInByAgent(agentPhone, userPhone, amount);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cash in successful");
            response.put("transaction", transaction);
            response.put("newBalance", agent.getUser().getBalance());

            logger.info("✅ Cash In Successful! New Balance: {}", agent.getUser().getBalance());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("❌ Cash In Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/pay-gas-bill")
    public ResponseEntity<?> payGasBill(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();
            String userPhone = (String) request.get("userPhone");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reference = (String) request.get("reference");

            logger.info("========== PAY GAS BILL ==========");
            logger.info("Agent: {}, User: {}, Amount: {}", agentPhone, userPhone, amount);

            AgentTransaction transaction = agentService.payBill(
                    agentPhone, userPhone, "GAS_BILL", amount, reference
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Gas bill paid successfully");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("❌ Gas Bill Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/pay-electricity-bill")
    public ResponseEntity<?> payElectricityBill(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();
            String userPhone = (String) request.get("userPhone");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reference = (String) request.get("reference");

            logger.info("========== PAY ELECTRICITY BILL ==========");
            logger.info("Agent: {}, User: {}, Amount: {}", agentPhone, userPhone, amount);

            AgentTransaction transaction = agentService.payBill(
                    agentPhone, userPhone, "ELECTRICITY_BILL", amount, reference
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Electricity bill paid successfully");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("❌ Electricity Bill Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/pay-university-bill")
    public ResponseEntity<?> payUniversityBill(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();
            String userPhone = (String) request.get("userPhone");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String reference = (String) request.get("reference");

            logger.info("========== PAY UNIVERSITY BILL ==========");
            logger.info("Agent: {}, User: {}, Amount: {}", agentPhone, userPhone, amount);

            AgentTransaction transaction = agentService.payBill(
                    agentPhone, userPhone, "UNIVERSITY_BILL", amount, reference
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "University bill paid successfully");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("❌ University Bill Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAgentTransactions(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();
            logger.info("📊 Getting transactions for Agent: {}", agentPhone);

            var transactions = agentService.getAgentTransactions(agentPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("❌ Transactions Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getAgentProfile(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String agentPhone = authentication.getName();
            logger.info("📊 Getting profile for Agent: {}", agentPhone);

            var profile = agentService.getAgentProfile(agentPhone);
            logger.info("✅ Profile Response: {}", profile);

            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            logger.error("❌ Profile Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}