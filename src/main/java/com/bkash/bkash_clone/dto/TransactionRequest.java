package com.bkash.bkash_clone.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequest {
    private String pin;
    private String receiverPhone;
    private String receiverEmail;
    private BigDecimal amount;
    private String description;
    private String merchantId; // payment এর জন্য
}