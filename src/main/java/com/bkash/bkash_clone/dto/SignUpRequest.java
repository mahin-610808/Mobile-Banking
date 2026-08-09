package com.bkash.bkash_clone.dto;



import jakarta.validation.constraints.*;
        import lombok.Data;

@Data
public class SignUpRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^01[3-9]\\d{8}$", message = "Invalid phone number")
    private String phoneNumber;

    // ✅ Email - এখন Required
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "PIN is required")
    @Size(min = 4, max = 4, message = "PIN must be 4 digits")
    @Pattern(regexp = "\\d{4}", message = "PIN must be 4 digits")
    private String pin;

    //new add
    // ✅ Agent ফিল্ড
    private String userType = "USER";
    private String businessName;
    private String nidNumber;
}