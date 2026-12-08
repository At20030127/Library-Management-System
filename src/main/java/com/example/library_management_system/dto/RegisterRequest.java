package com.example.library_management_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Pattern(regexp = "^[a-zA-Z0-9_.]{3,30}$",
                message = "Username must be 3-30 letters, digits, dots or underscores") String username,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password,
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid") String email,
        @Pattern(regexp = "^[0-9+\\- ]{7,15}$", message = "Phone must be 7-15 digits") String phone) {
}