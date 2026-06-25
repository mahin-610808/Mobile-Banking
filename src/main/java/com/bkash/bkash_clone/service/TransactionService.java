package com.bkash.bkash_clone.service;



import com.bkash.bkash_clone.dto.TransactionRequest;
import com.bkash.bkash_clone.model.Transaction;
import com.bkash.bkash_clone.model.TransactionStatus;
import com.bkash.bkash_clone.model.TransactionType;
import com.bkash.bkash_clone.model.User;
import com.bkash.bkash_clone.repository.TransactionRepository;
import com.bkash.bkash_clone.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TransactionService(TransactionRepository transactionRepository,
                              UserRepository userRepository,
                              PasswordEncoder passwordEncoder) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Transaction sendMoney(String senderPhone, TransactionRequest request) {
        User sender = userRepository.findByPhoneNumber(senderPhone)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        if (!passwordEncoder.matches(request.getPin(), sender.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        User receiver = null;
        if (request.getReceiverPhone() != null) {
            receiver = userRepository.findByPhoneNumber(request.getReceiverPhone())
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));
        } else if (request.getReceiverEmail() != null) {
            receiver = userRepository.findByEmail(request.getReceiverEmail())
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));
        } else {
            throw new RuntimeException("Receiver information required");
        }

        if (sender.getId().equals(receiver.getId())) {
            throw new RuntimeException("Cannot send money to yourself");
        }

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.01"));
        if (fee.compareTo(new BigDecimal("1")) < 0) {
            fee = new BigDecimal("1");
        }

        BigDecimal totalDeduction = request.getAmount().add(fee);

        if (sender.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for fee");
        }

        sender.setBalance(sender.getBalance().subtract(totalDeduction));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        userRepository.save(sender);
        userRepository.save(receiver);

        Transaction transaction = new Transaction();
        transaction.setSender(sender);
        transaction.setReceiver(receiver);
        transaction.setAmount(request.getAmount());
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.SEND_MONEY);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Send money");
        transaction.setReference("SEND_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction cashOut(String userPhone, TransactionRequest request) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.005"));
        if (fee.compareTo(new BigDecimal("0.50")) < 0) {
            fee = new BigDecimal("0.50");
        }

        BigDecimal totalDeduction = request.getAmount().add(fee);

        if (user.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for fee");
        }

        user.setBalance(user.getBalance().subtract(totalDeduction));
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setAmount(request.getAmount());
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.CASH_OUT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription("Cash out");
        transaction.setReference("COUT_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction cashIn(String userPhone, TransactionRequest request) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        user.setBalance(user.getBalance().add(request.getAmount()));
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setReceiver(user);
        transaction.setAmount(request.getAmount());
        transaction.setFee(BigDecimal.ZERO);
        transaction.setTransactionType(TransactionType.CASH_IN);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription("Cash in");
        transaction.setReference("CIN_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction mobileRecharge(String userPhone, TransactionRequest request) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.02"));

        BigDecimal totalDeduction = request.getAmount().add(fee);

        if (user.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for fee");
        }

        user.setBalance(user.getBalance().subtract(totalDeduction));
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setAmount(request.getAmount());
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.MOBILE_RECHARGE);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(request.getDescription() != null ?
                request.getDescription() : "Mobile recharge");
        transaction.setReference("RCH_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction makePayment(String userPhone, TransactionRequest request) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.01"));
        if (fee.compareTo(new BigDecimal("1")) < 0) {
            fee = new BigDecimal("1");
        }

        BigDecimal totalDeduction = request.getAmount().add(fee);

        if (user.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for fee");
        }

        user.setBalance(user.getBalance().subtract(totalDeduction));
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setAmount(request.getAmount());
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.PAYMENT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(request.getDescription() != null ?
                request.getDescription() : "Payment");
        transaction.setReference("PAY_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionHistory(String userPhone) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findBySenderOrReceiverOrderByTransactionDateDesc(user, user);
    }

    public List<Transaction> getSentTransactions(String userPhone) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findBySenderOrderByTransactionDateDesc(user);
    }

    public List<Transaction> getReceivedTransactions(String userPhone) {
        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByReceiverOrderByTransactionDateDesc(user);
    }
}