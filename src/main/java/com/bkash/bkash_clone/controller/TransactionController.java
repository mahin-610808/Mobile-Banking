package com.bkash.bkash_clone.controller;

import com.bkash.bkash_clone.dto.TransactionRequest;
import com.bkash.bkash_clone.model.Transaction;
import com.bkash.bkash_clone.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendMoney(Authentication authentication,
                                       @RequestBody TransactionRequest request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            logger.info("Send Money - User: {}, Receiver: {}, Amount: {}", userPhone, request.getReceiverPhone(), request.getAmount());

            Transaction transaction = transactionService.sendMoney(userPhone, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Money sent successfully");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Send Money Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ Cash Out - Agent Phone সহ
    @PostMapping("/cashout")
    public ResponseEntity<?> cashOut(Authentication authentication,
                                     @RequestBody Map<String, Object> request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            String agentPhone = (String) request.get("agentPhone");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String pin = (String) request.get("pin");

            logger.info("Cash Out - User: {}, Agent: {}, Amount: {}", userPhone, agentPhone, amount);

            Transaction transaction = transactionService.cashOut(userPhone, agentPhone, amount, pin);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cash out successful");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Cash Out Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cashin")
    public ResponseEntity<?> cashIn(Authentication authentication,
                                    @RequestBody TransactionRequest request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            logger.info("Cash In - User: {}, Amount: {}", userPhone, request.getAmount());

            Transaction transaction = transactionService.cashIn(userPhone, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cash in successful");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Cash In Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/recharge")
    public ResponseEntity<?> mobileRecharge(Authentication authentication,
                                            @RequestBody TransactionRequest request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            logger.info("Recharge - User: {}, Phone: {}, Amount: {}", userPhone, request.getReceiverPhone(), request.getAmount());

            Transaction transaction = transactionService.mobileRecharge(userPhone, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Recharge successful");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Recharge Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/payment")
    public ResponseEntity<?> makePayment(Authentication authentication,
                                         @RequestBody TransactionRequest request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            logger.info("Payment - User: {}, Amount: {}", userPhone, request.getAmount());

            Transaction transaction = transactionService.makePayment(userPhone, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment successful");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Payment Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getTransactionHistory(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getTransactionHistory(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("History Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/sent")
    public ResponseEntity<?> getSentTransactions(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getSentTransactions(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("Sent Transactions Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/received")
    public ResponseEntity<?> getReceivedTransactions(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getReceivedTransactions(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("Received Transactions Error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}