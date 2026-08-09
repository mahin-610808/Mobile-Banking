package com.bkash.bkash_clone.service;

import com.bkash.bkash_clone.dto.TransactionRequest;
import com.bkash.bkash_clone.model.AgentTransaction;
import com.bkash.bkash_clone.model.Transaction;
import com.bkash.bkash_clone.model.TransactionStatus;
import com.bkash.bkash_clone.model.TransactionType;
import com.bkash.bkash_clone.model.User;
import com.bkash.bkash_clone.repository.AgentTransactionRepository;
import com.bkash.bkash_clone.repository.TransactionRepository;
import com.bkash.bkash_clone.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AgentTransactionRepository agentTransactionRepository;
    private final AgentService agentService;

    public TransactionService(TransactionRepository transactionRepository,
                              UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              AgentTransactionRepository agentTransactionRepository,
                              AgentService agentService) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.agentTransactionRepository = agentTransactionRepository;
        this.agentService = agentService;
    }

    @Transactional
    public Transaction sendMoney(String senderPhone, TransactionRequest request) {
        // ✅ Negative Amount Check
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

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
    public Transaction cashOut(String userPhone, String agentPhone, BigDecimal amount, String pin) {
        // ✅ Negative Amount Check
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(pin, user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (user.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        User agent = userRepository.findByPhoneNumber(agentPhone)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        if (!"AGENT".equals(agent.getUserType())) {
            throw new RuntimeException("Invalid agent account");
        }

        BigDecimal fee = amount.multiply(new BigDecimal("0.005"));
        if (fee.compareTo(new BigDecimal("0.50")) < 0) {
            fee = new BigDecimal("0.50");
        }

        BigDecimal totalDeduction = amount.add(fee);

        if (user.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for fee");
        }

        user.setBalance(user.getBalance().subtract(totalDeduction));
        agent.setBalance(agent.getBalance().add(amount));

        userRepository.save(user);
        userRepository.save(agent);

        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setReceiver(agent);
        transaction.setAmount(amount);
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.CASH_OUT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription("Cash out via agent: " + agent.getFullName());
        transaction.setReference("COUT_" + System.currentTimeMillis());

        AgentTransaction agentTransaction = new AgentTransaction();
        agentTransaction.setAgent(agentService.getAgentByPhone(agentPhone));
        agentTransaction.setUser(user);
        agentTransaction.setTransactionType("CASH_OUT");
        agentTransaction.setAmount(amount);
        agentTransaction.setCommission(BigDecimal.ZERO);
        agentTransaction.setDescription("Cash out for user: " + user.getFullName());
        agentTransaction.setReference("AGENT_COUT_" + System.currentTimeMillis());

        agentTransactionRepository.save(agentTransaction);

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction cashIn(String userPhone, TransactionRequest request) {
        // ✅ Negative Amount Check
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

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
        // ✅ Negative Amount Check
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPinHash())) {
            throw new RuntimeException("Invalid PIN");
        }

        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        BigDecimal fee = BigDecimal.ZERO;
        user.setBalance(user.getBalance().subtract(request.getAmount()));
        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setAmount(request.getAmount());
        transaction.setFee(fee);
        transaction.setTransactionType(TransactionType.MOBILE_RECHARGE);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Mobile recharge");
        transaction.setReference("RCH_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction makePayment(String userPhone, TransactionRequest request) {
        // ✅ Negative Amount Check
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }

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
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Payment");
        transaction.setReference("PAY_" + System.currentTimeMillis());

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionHistory(String userPhone) {
        logger.info("📊 Getting transaction history for user: {}", userPhone);

        User user = userRepository.findByPhoneNumber(userPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Transaction> normalTransactions = transactionRepository.findBySenderOrReceiverOrderByTransactionDateDesc(user, user);
        logger.info("📊 Normal transactions found: {}", normalTransactions.size());

        List<AgentTransaction> agentTransactions = agentTransactionRepository.findByUserOrderByCreatedAtDesc(user);
        logger.info("📊 Agent transactions found: {}", agentTransactions.size());

        List<Transaction> allTransactions = new ArrayList<>(normalTransactions);

        for (AgentTransaction agentTx : agentTransactions) {
            Transaction tx = new Transaction();
            tx.setTransactionId(agentTx.getReference());
            tx.setSender(agentTx.getAgent().getUser());
            tx.setReceiver(agentTx.getUser());
            tx.setAmount(agentTx.getAmount().abs());
            tx.setFee(agentTx.getFee());
            tx.setTransactionType(TransactionType.CASH_IN);
            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setTransactionDate(agentTx.getCreatedAt());
            tx.setDescription("Cash In via Agent: " + agentTx.getAgent().getBusinessName());
            tx.setReference(agentTx.getReference());
            allTransactions.add(tx);
        }

        allTransactions.sort((t1, t2) -> t2.getTransactionDate().compareTo(t1.getTransactionDate()));
        logger.info("📊 Total transactions: {}", allTransactions.size());

        return allTransactions;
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