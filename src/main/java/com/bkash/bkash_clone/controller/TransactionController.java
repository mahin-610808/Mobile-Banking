package com.bkash.bkash_clone.controller;



import com.bkash.bkash_clone.dto.TransactionRequest;
import com.bkash.bkash_clone.model.Transaction;
import com.bkash.bkash_clone.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
        import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendMoney(Authentication authentication,
                                       @RequestBody TransactionRequest request) {
        try {
            String userPhone = authentication.getName();
            Transaction transaction = transactionService.sendMoney(userPhone, request);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cashout")
    public ResponseEntity<?> cashOut(Authentication authentication,
                                     @RequestBody TransactionRequest request) {
        try {
            String userPhone = authentication.getName();
            Transaction transaction = transactionService.cashOut(userPhone, request);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cashin")
    public ResponseEntity<?> cashIn(Authentication authentication,
                                    @RequestBody TransactionRequest request) {
        try {
            String userPhone = authentication.getName();
            Transaction transaction = transactionService.cashIn(userPhone, request);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/recharge")
    public ResponseEntity<?> mobileRecharge(Authentication authentication,
                                            @RequestBody TransactionRequest request) {
        try {
            String userPhone = authentication.getName();
            Transaction transaction = transactionService.mobileRecharge(userPhone, request);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/payment")
    public ResponseEntity<?> makePayment(Authentication authentication,
                                         @RequestBody TransactionRequest request) {
        try {
            String userPhone = authentication.getName();
            Transaction transaction = transactionService.makePayment(userPhone, request);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getTransactionHistory(Authentication authentication) {
        try {
            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getTransactionHistory(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/sent")
    public ResponseEntity<?> getSentTransactions(Authentication authentication) {
        try {
            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getSentTransactions(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/received")
    public ResponseEntity<?> getReceivedTransactions(Authentication authentication) {
        try {
            String userPhone = authentication.getName();
            List<Transaction> transactions = transactionService.getReceivedTransactions(userPhone);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}