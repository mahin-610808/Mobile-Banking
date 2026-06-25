package com.bkash.bkash_clone.dto;



import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String message;
    private UserDTO user;
}