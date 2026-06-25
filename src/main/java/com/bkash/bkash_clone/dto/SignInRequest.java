package com.bkash.bkash_clone.dto;



import lombok.Data;

@Data
public class SignInRequest {
    private String phoneNumber;
    private String pin;
}