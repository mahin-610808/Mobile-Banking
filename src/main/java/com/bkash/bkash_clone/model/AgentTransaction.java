
package com.bkash.bkash_clone.model;

import jakarta.persistence.*;
        import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "agent_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String transactionType;  // CASH_IN, GAS_BILL, ELECTRICITY_BILL, UNIVERSITY_BILL

    @Column(nullable = false)
    private BigDecimal amount;

    private BigDecimal commission = BigDecimal.ZERO;

    private BigDecimal fee = BigDecimal.ZERO;

    private String description;

    private String reference;

    private String status = "COMPLETED";

    private LocalDateTime createdAt = LocalDateTime.now();
}