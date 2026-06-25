package com.bkash.bkash_clone.repository;



import com.bkash.bkash_clone.model.Transaction;
import com.bkash.bkash_clone.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySenderOrderByTransactionDateDesc(User sender);
    List<Transaction> findByReceiverOrderByTransactionDateDesc(User receiver);
    List<Transaction> findBySenderOrReceiverOrderByTransactionDateDesc(User sender, User receiver);
}