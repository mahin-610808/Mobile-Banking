package com.bkash.bkash_clone.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequest {
    private String pin;
    private String receiverPhone;
    private String receiverEmail;
    private String agentPhone;  // ✅ Agent Phone যোগ করুন
    private BigDecimal amount;
    private String description;
    private String merchantId;
    private String phoneNumber;
    private String reference;
}