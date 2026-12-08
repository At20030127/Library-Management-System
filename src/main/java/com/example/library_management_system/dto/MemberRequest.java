package com.example.library_management_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MemberRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid") String email,
        @Pattern(regexp = "^[0-9+\\- ]{7,15}$", message = "Phone must be 7-15 digits") String phone) {
}