package com.sachin.eventplatform.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100,message = "Name must not exceed 100 char length")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 10,max = 30,message = "Password must contain 10 to 30 char")
        String password,
        @NotBlank(message="Phone number is required")
        @Size(min = 10, max = 10, message = "Phone number must be exactly 10 digit only")
        @Pattern(regexp = "\\d+",message = "Only digits are allowed")
        String phoneNumber
) {
}
