package com.bkash.bkash_clone.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequest {
    private String pin;
    private String receiverPhone;    // send, recharge, payment এর জন্য
    private String receiverEmail;    // optional
    private BigDecimal amount;       // সব জায়গায় লাগে
    private String description;      // optional
    private String merchantId;       // payment এর জন্য

    // ✅ এগুলো যোগ করুন (যদি ফ্রন্টএন্ড থেকে আসে)
    private String phoneNumber;      // কখনও কখনও phoneNumber নামেও আসতে পারে
    private String reference;        // payment reference
}