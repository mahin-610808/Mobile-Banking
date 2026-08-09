package com.bkash.bkash_clone.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UserDTO {
    private Long id;
    private String phoneNumber;
    private String email;
    private String fullName;
    private BigDecimal balance;
    private String userType;  // ✅ যোগ করুন
}